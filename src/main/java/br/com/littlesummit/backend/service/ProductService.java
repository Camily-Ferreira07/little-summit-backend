package br.com.littlesummit.backend.service;

import br.com.littlesummit.backend.dto.ProductMaterialItemDTO;
import br.com.littlesummit.backend.dto.ProductRequestDTO;
import br.com.littlesummit.backend.dto.ProductResponseDTO;
import br.com.littlesummit.backend.exception.BusinessRuleException;
import br.com.littlesummit.backend.exception.ConflictException;
import br.com.littlesummit.backend.exception.ResourceNotFoundException;
import br.com.littlesummit.backend.model.Material;
import br.com.littlesummit.backend.model.Product;
import br.com.littlesummit.backend.model.ProductMaterial;
import br.com.littlesummit.backend.model.ProductMaterialId;
import br.com.littlesummit.backend.repository.MaterialRepository;
import br.com.littlesummit.backend.repository.ProductRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final MaterialRepository materialRepository;

    @Transactional(readOnly = true)
    public List<ProductResponseDTO> findAll() {
        return productRepository.findAllByOrderByNameAsc().stream()
                .map(ProductResponseDTO::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponseDTO> findActive() {
        return productRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(ProductResponseDTO::from)
                .toList();
    }

    @Transactional
    public ProductResponseDTO create(ProductRequestDTO request) {
        String normalizedName = request.name().trim();
        if (productRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new ConflictException("Já existe um produto com o nome '" + normalizedName + "'.");
        }
        validateUniqueMaterials(request.materials());

        Product product = Product.builder()
                .name(normalizedName)
                .description(request.description() != null ? request.description().trim() : null)
                .active(request.active() != null ? request.active() : true)
                .build();

        product = productRepository.saveAndFlush(product);
        attachRecipe(product, request.materials());

        return ProductResponseDTO.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponseDTO update(Long id, ProductRequestDTO request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado: id " + id));

        String normalizedName = request.name().trim();
        if (!product.getName().equalsIgnoreCase(normalizedName)
                && productRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new ConflictException("Já existe um produto com o nome '" + normalizedName + "'.");
        }
        validateUniqueMaterials(request.materials());

        product.setName(normalizedName);
        product.setDescription(request.description() != null ? request.description().trim() : null);
        if (request.active() != null) {
            product.setActive(request.active());
        }

        product.getMaterials().clear();
        product = productRepository.saveAndFlush(product);
        attachRecipe(product, request.materials());

        return ProductResponseDTO.from(productRepository.save(product));
    }

    private void validateUniqueMaterials(List<ProductMaterialItemDTO> items) {
        Set<Long> seen = new HashSet<>();
        for (ProductMaterialItemDTO item : items) {
            if (!seen.add(item.materialId())) {
                throw new BusinessRuleException("A receita contém insumos duplicados (id " + item.materialId() + ").");
            }
        }
    }

    private void attachRecipe(Product product, List<ProductMaterialItemDTO> items) {
        for (ProductMaterialItemDTO item : items) {
            Material material = materialRepository.findById(item.materialId())
                    .orElseThrow(() -> new ResourceNotFoundException("Insumo não encontrado: id " + item.materialId()));

            ProductMaterial pm = ProductMaterial.builder()
                    .id(new ProductMaterialId(product.getId(), material.getId()))
                    .product(product)
                    .material(material)
                    .quantityPerUnit(item.quantityPerUnit())
                    .build();

            product.getMaterials().add(pm);
        }
    }
}