
package br.com.littlesummit.backend.dto;

import br.com.littlesummit.backend.model.Material;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO de consulta dos materiais e da situação do estoque.
 */
public record MaterialResponseDTO(
        Long id,
        String name,
        String unit,
        BigDecimal currentQuantity,
        BigDecimal minimumQuantity,
        boolean lowStock,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static MaterialResponseDTO from(Material material) {
        return new MaterialResponseDTO(
                material.getId(),
                material.getName(),
                material.getUnit(),
                material.getCurrentQuantity(),
                material.getMinimumQuantity(),
                material.getCurrentQuantity()
                        .compareTo(material.getMinimumQuantity()) <= 0,
                material.getCreatedAt(),
                material.getUpdatedAt()
        );
    }
}
