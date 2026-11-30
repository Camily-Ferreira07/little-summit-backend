package br.com.littlesummit.backend.dto;

import br.com.littlesummit.backend.model.ProductMaterial;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record ProductMaterialItemDTO(
        @NotNull(message = "O insumo é obrigatório.")
        Long materialId,

        String materialName,

        String unit,

        @NotNull(message = "A quantidade por unidade é obrigatória.")
        @DecimalMin(value = "0.01", message = "A quantidade por unidade deve ser maior que zero.")
        BigDecimal quantityPerUnit
) {
    public static ProductMaterialItemDTO from(ProductMaterial pm) {
        return new ProductMaterialItemDTO(
                pm.getMaterial().getId(),
                pm.getMaterial().getName(),
                pm.getMaterial().getUnit(),
                pm.getQuantityPerUnit()
        );
    }
}