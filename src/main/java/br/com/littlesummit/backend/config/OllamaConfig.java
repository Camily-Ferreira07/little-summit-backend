package br.com.littlesummit.backend.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "ollama")
public class OllamaConfig {

    private String baseUrl = "http://localhost:11434";

    private String model = "qwen2.5:7b";

    private int timeoutSeconds = 120;

    private double temperature = 0.2;

    private int contextLength = 4096;
}