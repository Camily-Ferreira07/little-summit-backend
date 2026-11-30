package br.com.littlesummit.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record MaterialRequestDTO(
        @NotBlank(message = "O nome do insumo é obrigatório.")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
        String name,

        @NotBlank(message = "A unidade de medida é obrigatória.")
        @Size(max = 20, message = "A unidade deve ter no máximo 20 caracteres.")
        String unit,

        @DecimalMin(value = "0.00", message = "A quantidade atual não pode ser negativa.")
        BigDecimal currentQuantity,

        @DecimalMin(value = "0.00", message = "A quantidade mínima não pode ser negativa.")
        BigDecimal minimumQuantity
) {
}