
package br.com.littlesummit.backend.dto;

import br.com.littlesummit.backend.model.Product;
import java.time.LocalDateTime;

/**
 * DTO de consulta dos produtos cadastrados.
 */
public record ProductResponseDTO(
        Long id,
        String name,
        String description,
        Boolean active,
        LocalDateTime createdAt
) {

    public static ProductResponseDTO from(Product product) {
        return new ProductResponseDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getActive(),
                product.getCreatedAt()
        );
    }
}
