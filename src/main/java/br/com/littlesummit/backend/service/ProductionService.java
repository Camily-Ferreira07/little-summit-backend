package br.com.littlesummit.backend.service;

import br.com.littlesummit.backend.dto.MaterialRequirementDTO;
import br.com.littlesummit.backend.dto.ProductionOrderResponseDTO;
import br.com.littlesummit.backend.dto.ProductionSimulationRequestDTO;
import br.com.littlesummit.backend.dto.ProductionSimulationResponseDTO;
import br.com.littlesummit.backend.exception.BusinessRuleException;
import br.com.littlesummit.backend.exception.ResourceNotFoundException;
import br.com.littlesummit.backend.model.Material;
import br.com.littlesummit.backend.model.MovementType;
import br.com.littlesummit.backend.model.OrderStatus;
import br.com.littlesummit.backend.model.Product;
import br.com.littlesummit.backend.model.ProductMaterial;
import br.com.littlesummit.backend.model.ProductionOrder;
import br.com.littlesummit.backend.model.StockMovement;
import br.com.littlesummit.backend.model.User;
import br.com.littlesummit.backend.repository.MaterialRepository;
import br.com.littlesummit.backend.repository.ProductRepository;
import br.com.littlesummit.backend.repository.ProductionOrderRepository;
import br.com.littlesummit.backend.repository.StockMovementRepository;
import br.com.littlesummit.backend.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

/**
 * Serviço de produção: simula a viabilidade de uma ordem e a executa de forma atômica,
 * debitando o estoque, registrando as saídas e gravando a auditoria na mesma transação.
 */
@Service
@RequiredArgsConstructor
public class ProductionService {

    private final ProductRepository productRepository;
    private final MaterialRepository materialRepository;
    private final ProductionOrderRepository productionOrderRepository;
    private final StockMovementRepository stockMovementRepository;
    private final UserRepository userRepository;
    private final HistoryService historyService;

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Simula uma produção sem alterar o banco: calcula a necessidade de cada insumo e compara com o saldo.
     *
     * @param request produto e quantidade desejada
     * @return viabilidade da produção e detalhe de cada insumo (necessário, disponível e faltante)
     * @throws ResourceNotFoundException se o produto não existir
     * @throws BusinessRuleException     se o produto estiver inativo ou não tiver receita cadastrada
     */
    @Transactional(readOnly = true)
    public ProductionSimulationResponseDTO simular(ProductionSimulationRequestDTO request) {
        Product product = buscarProdutoProduzivel(request.productId());
        List<MaterialRequirementDTO> itens = calcularNecessidades(product, request.quantity());
        boolean viavel = itens.stream().allMatch(MaterialRequirementDTO::sufficient);

        return new ProductionSimulationResponseDTO(
                product.getId(), product.getName(), request.quantity(), viavel, itens);
    }

    /**
     * Executa uma ordem de produção de forma atômica.
     *
     * <p>Os insumos são bloqueados no banco (em ordem de id, para evitar deadlock), o saldo é conferido e,
     * só se todos os insumos forem suficientes, o estoque é debitado, a ordem é gravada como COMPLETED,
     * cada consumo vira uma movimentação OUT e a operação é registrada no histórico. Se qualquer insumo
     * faltar, uma {@link BusinessRuleException} aborta a transação inteira e o saldo permanece intacto.</p>
     *
     * @param request  produto e quantidade a produzir
     * @param username login do usuário autenticado
     * @return ordem de produção criada
     * @throws ResourceNotFoundException se o usuário ou o produto não existir
     * @throws BusinessRuleException     se o produto for inválido para produção ou faltar insumo
     */
    @Transactional
    public ProductionOrderResponseDTO executar(ProductionSimulationRequestDTO request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + username));
        Product product = buscarProdutoProduzivel(request.productId());

        // Bloqueia e recarrega os insumos (ordem por id evita deadlock entre ordens simultâneas).
        product.getMaterials().stream()
                .map(ProductMaterial::getMaterial)
                .sorted(Comparator.comparing(Material::getId))
                .forEach(material -> entityManager.refresh(material, LockModeType.PESSIMISTIC_WRITE));

        List<String> faltas = calcularNecessidades(product, request.quantity()).stream()
                .filter(item -> !item.sufficient())
                .map(item -> String.format("%s (necessário %s %s, disponível %s %s)",
                        item.materialName(),
                        item.required().toPlainString(), item.unit(),
                        item.available().toPlainString(), item.unit()))
                .toList();

        if (!faltas.isEmpty()) {
            throw new BusinessRuleException("Estoque insuficiente para produzir: " + String.join("; ", faltas));
        }

        ProductionOrder order = productionOrderRepository.save(ProductionOrder.builder()
                .product(product)
                .user(user)
                .quantity(request.quantity())
                .status(OrderStatus.COMPLETED)
                .build());

        for (ProductMaterial item : product.getMaterials()) {
            Material material = item.getMaterial();
            BigDecimal consumo = quantidadeNecessaria(item, request.quantity());

            material.setCurrentQuantity(material.getCurrentQuantity().subtract(consumo));
            materialRepository.save(material);

            stockMovementRepository.save(StockMovement.builder()
                    .material(material)
                    .productionOrder(order)
                    .user(user)
                    .type(MovementType.OUT)
                    .quantity(consumo)
                    .notes("Consumo na ordem de produção #" + order.getId())
                    .build());
        }

        historyService.registrar(user, "PRODUCTION", "ORDER", order.getId(),
                String.format("Produção de %d un. de %s (ordem #%d)",
                        request.quantity(), product.getName(), order.getId()));

        return ProductionOrderResponseDTO.from(order);
    }

    /**
     * Lista as ordens de produção, da mais recente para a mais antiga.
     *
     * @return ordens de produção em ordem decrescente de criação
     */
    @Transactional(readOnly = true)
    public List<ProductionOrderResponseDTO> listar() {
        return productionOrderRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(ProductionOrderResponseDTO::from)
                .toList();
    }

    private Product buscarProdutoProduzivel(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado: id " + productId));

        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new BusinessRuleException("O produto \"" + product.getName() + "\" está inativo e não pode ser produzido.");
        }
        if (product.getMaterials().isEmpty()) {
            throw new BusinessRuleException("O produto \"" + product.getName() + "\" não possui receita cadastrada.");
        }
        return product;
    }

    private List<MaterialRequirementDTO> calcularNecessidades(Product product, int quantidade) {
        return product.getMaterials().stream()
                .sorted(Comparator.comparing((ProductMaterial item) -> item.getMaterial().getName()))
                .map(item -> {
                    Material material = item.getMaterial();
                    BigDecimal necessario = quantidadeNecessaria(item, quantidade);
                    BigDecimal disponivel = material.getCurrentQuantity();
                    BigDecimal faltante = necessario.subtract(disponivel).max(BigDecimal.ZERO)
                            .setScale(2, RoundingMode.HALF_UP);
                    return new MaterialRequirementDTO(
                            material.getId(), material.getName(), material.getUnit(),
                            necessario, disponivel, faltante, disponivel.compareTo(necessario) >= 0);
                })
                .toList();
    }

    private BigDecimal quantidadeNecessaria(ProductMaterial item, int quantidade) {
        return item.getQuantityPerUnit()
                .multiply(BigDecimal.valueOf(quantidade))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
