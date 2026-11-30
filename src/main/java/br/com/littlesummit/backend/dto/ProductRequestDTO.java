package br.com.littlesummit.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ProductRequestDTO(
        @NotBlank(message = "O nome do produto é obrigatório.")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
        String name,

        @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")
        String description,

        Boolean active,

        @NotEmpty(message = "A receita deve conter pelo menos um insumo.")
        @Valid
        List<ProductMaterialItemDTO> materials
) {
}