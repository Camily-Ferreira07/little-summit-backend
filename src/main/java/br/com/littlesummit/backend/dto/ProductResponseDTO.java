package br.com.littlesummit.backend.dto;

import br.com.littlesummit.backend.model.Product;
import java.time.LocalDateTime;
import java.util.List;

public record ProductResponseDTO(
        Long id,
        String name,
        String description,
        Boolean active,
        LocalDateTime createdAt,
        List<ProductMaterialItemDTO> materials
) {
    public static ProductResponseDTO from(Product product) {
        List<ProductMaterialItemDTO> items = product.getMaterials() == null
                ? List.of()
                : product.getMaterials().stream()
                .map(ProductMaterialItemDTO::from)
                .toList();

        return new ProductResponseDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getActive(),
                product.getCreatedAt(),
                items
        );
    }
}