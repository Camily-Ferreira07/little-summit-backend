package br.com.littlesummit.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiRequestDTO(

        @NotBlank(message = "A pergunta é obrigatória.")
        @Size(max = 2000, message = "Limite de 2000 caracteres.")
        String pergunta

) {}