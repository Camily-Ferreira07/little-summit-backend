package br.com.littlesummit.backend.service;

import br.com.littlesummit.backend.dto.StockMovementRequestDTO;
import br.com.littlesummit.backend.dto.StockMovementResponseDTO;
import br.com.littlesummit.backend.exception.BusinessRuleException;
import br.com.littlesummit.backend.exception.ResourceNotFoundException;
import br.com.littlesummit.backend.model.Material;
import br.com.littlesummit.backend.model.MovementType;
import br.com.littlesummit.backend.model.StockMovement;
import br.com.littlesummit.backend.model.User;
import br.com.littlesummit.backend.repository.MaterialRepository;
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
import java.util.List;

/**
 * Serviço de movimentações de estoque: consulta o histórico de movimentos e registra entradas
 * e ajustes manuais, atualizando o saldo do insumo na mesma transação.
 */
@Service
@RequiredArgsConstructor
public class StockMovementService {

    private static final int MAX_NOTES = 255;

    private final StockMovementRepository stockMovementRepository;
    private final MaterialRepository materialRepository;
    private final UserRepository userRepository;
    private final HistoryService historyService;

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Lista todas as movimentações, da mais recente para a mais antiga.
     *
     * @return movimentações de estoque
     */
    @Transactional(readOnly = true)
    public List<StockMovementResponseDTO> listar() {
        return stockMovementRepository.findAllByOrderByOccurredAtDesc().stream()
                .map(StockMovementResponseDTO::from)
                .toList();
    }

    /**
     * Lista as movimentações de um insumo, da mais recente para a mais antiga.
     *
     * @param materialId identificador do insumo
     * @return movimentações do insumo
     * @throws ResourceNotFoundException se o insumo não existir
     */
    @Transactional(readOnly = true)
    public List<StockMovementResponseDTO> listarPorInsumo(Long materialId) {
        if (!materialRepository.existsById(materialId)) {
            throw new ResourceNotFoundException("Insumo não encontrado: id " + materialId);
        }
        return stockMovementRepository.findByMaterialIdOrderByOccurredAtDesc(materialId).stream()
                .map(StockMovementResponseDTO::from)
                .toList();
    }

    /**
     * Registra uma movimentação manual e atualiza o saldo do insumo.
     *
     * <ul>
     *   <li>{@code IN}: soma a quantidade informada ao saldo (deve ser maior que zero).</li>
     *   <li>{@code ADJUSTMENT}: a quantidade informada passa a ser o novo saldo; a movimentação grava
     *       a diferença (em módulo) e a observação indica o saldo anterior e o novo.</li>
     *   <li>{@code OUT}: não é aceito aqui, pois as saídas são geradas pelas ordens de produção.</li>
     * </ul>
     *
     * @param request  dados da movimentação
     * @param username login do usuário autenticado
     * @return movimentação registrada
     * @throws ResourceNotFoundException se o usuário ou o insumo não existir
     * @throws BusinessRuleException     se o tipo ou a quantidade forem inválidos
     */
    @Transactional
    public StockMovementResponseDTO registrar(StockMovementRequestDTO request, String username) {
        if (request.type() == MovementType.OUT) {
            throw new BusinessRuleException(
                    "Saídas de estoque são geradas automaticamente pelas ordens de produção. Use IN (entrada) ou ADJUSTMENT (ajuste).");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + username));
        Material material = materialRepository.findById(request.materialId())
                .orElseThrow(() -> new ResourceNotFoundException("Insumo não encontrado: id " + request.materialId()));

        // Bloqueia e recarrega o insumo para evitar atualização concorrente do saldo.
        entityManager.refresh(material, LockModeType.PESSIMISTIC_WRITE);

        BigDecimal informado = request.quantity().setScale(2, RoundingMode.HALF_UP);
        BigDecimal saldoAtual = material.getCurrentQuantity();
        BigDecimal novoSaldo;
        BigDecimal quantidadeMovimento;
        String observacao = request.notes() == null ? "" : request.notes().trim();
        String acao;
        String descricao;

        if (request.type() == MovementType.IN) {
            if (informado.signum() <= 0) {
                throw new BusinessRuleException("A quantidade de uma entrada deve ser maior que zero.");
            }
            novoSaldo = saldoAtual.add(informado);
            quantidadeMovimento = informado;
            acao = "STOCK_IN";
            descricao = String.format("Entrada de %s %s de %s (saldo: %s)",
                    informado.toPlainString(), material.getUnit(), material.getName(), novoSaldo.toPlainString());
        } else {
            novoSaldo = informado;
            BigDecimal diferenca = novoSaldo.subtract(saldoAtual);
            if (diferenca.signum() == 0) {
                throw new BusinessRuleException("O saldo informado é igual ao saldo atual do insumo.");
            }
            quantidadeMovimento = diferenca.abs();
            acao = "STOCK_ADJUST";
            String ajuste = String.format("Ajuste de saldo: %s -> %s %s",
                    saldoAtual.toPlainString(), novoSaldo.toPlainString(), material.getUnit());
            observacao = observacao.isEmpty() ? ajuste : ajuste + " | " + observacao;
            descricao = String.format("Ajuste de estoque de %s: %s -> %s %s",
                    material.getName(), saldoAtual.toPlainString(), novoSaldo.toPlainString(), material.getUnit());
        }

        if (observacao.length() > MAX_NOTES) {
            observacao = observacao.substring(0, MAX_NOTES);
        }

        material.setCurrentQuantity(novoSaldo);
        materialRepository.save(material);

        StockMovement movement = stockMovementRepository.save(StockMovement.builder()
                .material(material)
                .user(user)
                .type(request.type())
                .quantity(quantidadeMovimento)
                .notes(observacao.isEmpty() ? null : observacao)
                .build());

        historyService.registrar(user, acao, "MATERIAL", material.getId(), descricao);

        return StockMovementResponseDTO.from(movement);
    }
}
