
package br.com.littlesummit.backend.controller;

import br.com.littlesummit.backend.config.OllamaConfig;
import br.com.littlesummit.backend.dto.AiRequestDTO;
import br.com.littlesummit.backend.dto.AiResponseDTO;
import br.com.littlesummit.backend.service.AiService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;
    private final OllamaConfig ollamaConfig;

    @GetMapping("/status")
    public ResponseEntity<?> status() {

        boolean disponivel = aiService.disponivel();

        return ResponseEntity.ok(Map.of(
                "disponivel", disponivel,
                "assistente", "Summit AI",
                "modelo", ollamaConfig.getModel()
        ));
    }

    @PostMapping("/chat")
    public ResponseEntity<?> conversar(
            @Valid @RequestBody AiRequestDTO request) {

        try {

            String resposta =
                    aiService.responder(request.pergunta());

            return ResponseEntity.ok(
                    new AiResponseDTO(
                            resposta,
                            ollamaConfig.getModel(),
                            LocalDateTime.now()
                    )
            );

        } catch (RestClientException e) {

            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "erro",
                            "A Summit AI está temporariamente indisponível."
                    ));

        } catch (IllegalStateException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of(
                            "erro",
                            "Não foi possível obter uma resposta da IA."
                    ));
        }
    }
}
