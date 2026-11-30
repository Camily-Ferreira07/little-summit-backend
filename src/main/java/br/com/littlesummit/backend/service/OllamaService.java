
package br.com.littlesummit.backend.service;

import br.com.littlesummit.backend.config.OllamaConfig;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class OllamaService {

    private final OllamaConfig config;
    private final RestClient restClient;

    public OllamaService(OllamaConfig config) {

        this.config = config;

        var requestFactory =
                new SimpleClientHttpRequestFactory();

        requestFactory.setConnectTimeout(
                Duration.ofSeconds(10));

        requestFactory.setReadTimeout(
                Duration.ofSeconds(config.getTimeoutSeconds()));

        this.restClient = RestClient.builder()
                .baseUrl(config.getBaseUrl())
                .requestFactory(requestFactory)
                .build();
    }

    public String conversar(
            String instrucoes,
            String pergunta) {

        var body = Map.of(
                "model", config.getModel(),
                "stream", false,
                "messages", List.of(
                        Map.of(
                                "role", "system",
                                "content", instrucoes
                        ),
                        Map.of(
                                "role", "user",
                                "content", pergunta
                        )
                ),
                "options", Map.of(
                        "temperature", config.getTemperature(),
                        "num_ctx", config.getContextLength(),
                        "num_predict", 512
                )
        );

        OllamaResponse response = restClient.post()
                .uri("/api/chat")
                .body(body)
                .retrieve()
                .body(OllamaResponse.class);

        if (response == null ||
                response.message() == null ||
                response.message().content() == null ||
                response.message().content().isBlank()) {

            throw new IllegalStateException(
                    "O Ollama não retornou uma resposta válida.");
        }

        return response.message().content();
    }

    public boolean disponivel() {

        try {

            restClient.get()
                    .uri("/api/tags")
                    .retrieve()
                    .toBodilessEntity();

            return true;

        } catch (Exception e) {

            return false;
        }
    }

    public record OllamaResponse(
            OllamaMessage message
    ) {}

    public record OllamaMessage(
            String role,
            String content
    ) {}
}
