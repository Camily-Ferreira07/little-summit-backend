package br.com.littlesummit.backend.dto;

import br.com.littlesummit.backend.model.MovementType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Corpo da requisição para registrar uma movimentação manual de estoque.
 *
 * <p>Tipos aceitos: {@code IN} (entrada: soma a quantidade ao saldo) e {@code ADJUSTMENT}
 * (ajuste: a quantidade informada passa a ser o novo saldo do insumo).</p>
 *
 * @param materialId identificador do insumo
 * @param type       tipo da movimentação (IN ou ADJUSTMENT)
 * @param quantity   quantidade da entrada ou novo saldo do ajuste
 * @param notes      observação opcional (até 255 caracteres)
 */
public record StockMovementRequestDTO(
        @NotNull(message = "O insumo é obrigatório.")
        Long materialId,

        @NotNull(message = "O tipo da movimentação é obrigatório.")
        MovementType type,

        @NotNull(message = "A quantidade é obrigatória.")
        @DecimalMin(value = "0.00", message = "A quantidade não pode ser negativa.")
        @Digits(integer = 8, fraction = 2, message = "A quantidade aceita até 8 dígitos inteiros e 2 decimais.")
        BigDecimal quantity,

        @Size(max = 255, message = "A observação deve ter no máximo 255 caracteres.")
        String notes
) {
}
