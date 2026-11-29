package br.com.littlesummit.backend.dto;

import br.com.littlesummit.backend.model.OrderStatus;
import br.com.littlesummit.backend.model.ProductionOrder;

import java.time.LocalDateTime;

/**
 * Dados de uma ordem de produção devolvidos pela API.
 *
 * @param id          identificador da ordem
 * @param productId   identificador do produto
 * @param productName nome do produto
 * @param userId      identificador do usuário responsável
 * @param userName    nome do usuário responsável
 * @param quantity    quantidade produzida
 * @param status      situação da ordem
 * @param createdAt   data e hora de criação
 * @param completedAt data e hora de conclusão
 */
public record ProductionOrderResponseDTO(
        Long id,
        Long productId,
        String productName,
        Long userId,
        String userName,
        Integer quantity,
        OrderStatus status,
        LocalDateTime createdAt,
        LocalDateTime completedAt
) {

    /**
     * Converte a entidade de ordem de produção no DTO de resposta.
     *
     * @param order ordem de produção
     * @return DTO correspondente
     */
    public static ProductionOrderResponseDTO from(ProductionOrder order) {
        return new ProductionOrderResponseDTO(
                order.getId(),
                order.getProduct().getId(),
                order.getProduct().getName(),
                order.getUser().getId(),
                order.getUser().getName(),
                order.getQuantity(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getCompletedAt()
        );
    }
}
