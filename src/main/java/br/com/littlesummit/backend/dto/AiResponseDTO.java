package br.com.littlesummit.backend.dto;

import java.time.LocalDateTime;

public record AiResponseDTO(

        String resposta,
        String modelo,
        LocalDateTime dataHora

) {}