package br.com.littlesummit.backend.dto;

import java.util.List;

/**
 * Resultado da simulação de produção: indica se é viável e quanto falta de cada insumo.
 *
 * @param productId   identificador do produto simulado
 * @param productName nome do produto simulado
 * @param quantity    quantidade de unidades simulada
 * @param feasible    {@code true} quando todos os insumos têm saldo suficiente
 * @param materials   necessidade de cada insumo da receita
 */
public record ProductionSimulationResponseDTO(
        Long productId,
        String productName,
        Integer quantity,
        boolean feasible,
        List<MaterialRequirementDTO> materials
) {
}
