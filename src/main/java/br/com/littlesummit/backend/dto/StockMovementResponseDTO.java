package br.com.littlesummit.backend.dto;

import br.com.littlesummit.backend.model.MovementType;
import br.com.littlesummit.backend.model.StockMovement;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Dados de uma movimentação de estoque devolvidos pela API.
 *
 * @param id                identificador da movimentação
 * @param materialId        identificador do insumo
 * @param materialName      nome do insumo
 * @param unit              unidade de medida do insumo
 * @param productionOrderId ordem de produção que originou a saída (nulo em movimentações manuais)
 * @param userId            identificador do usuário responsável
 * @param userName          nome do usuário responsável
 * @param type              tipo da movimentação (IN, OUT ou ADJUSTMENT)
 * @param quantity          quantidade movimentada
 * @param notes             observações
 * @param occurredAt        data e hora da movimentação
 */
public record StockMovementResponseDTO(
        Long id,
        Long materialId,
        String materialName,
        String unit,
        Long productionOrderId,
        Long userId,
        String userName,
        MovementType type,
        BigDecimal quantity,
        String notes,
        LocalDateTime occurredAt
) {

    /**
     * Converte a entidade de movimentação no DTO de resposta.
     *
     * @param movement movimentação de estoque
     * @return DTO correspondente
     */
    public static StockMovementResponseDTO from(StockMovement movement) {
        return new StockMovementResponseDTO(
                movement.getId(),
                movement.getMaterial().getId(),
                movement.getMaterial().getName(),
                movement.getMaterial().getUnit(),
                movement.getProductionOrder() != null ? movement.getProductionOrder().getId() : null,
                movement.getUser().getId(),
                movement.getUser().getName(),
                movement.getType(),
                movement.getQuantity(),
                movement.getNotes(),
                movement.getOccurredAt()
        );
    }
}
