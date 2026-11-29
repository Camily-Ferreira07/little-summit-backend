package br.com.littlesummit.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Corpo da requisição para simular ou executar uma ordem de produção.
 *
 * @param productId identificador do produto a ser produzido
 * @param quantity  quantidade de unidades desejada (mínimo 1)
 */
public record ProductionSimulationRequestDTO(
        @NotNull(message = "O produto é obrigatório.")
        Long productId,

        @NotNull(message = "A quantidade é obrigatória.")
        @Min(value = 1, message = "A quantidade deve ser de pelo menos 1 unidade.")
        Integer quantity
) {
}
