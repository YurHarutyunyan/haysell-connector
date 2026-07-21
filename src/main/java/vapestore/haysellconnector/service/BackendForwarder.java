package vapestore.haysellconnector.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.Map;

@Service
public class BackendForwarder {

    private static final Logger log = LoggerFactory.getLogger(BackendForwarder.class);

    private final WebClient webClient;
    private final String internalToken;

    public BackendForwarder(WebClient.Builder webClientBuilder,
                             @Value("${backend.internal-url}") String backendInternalUrl,
                             @Value("${backend.internal-token}") String internalToken) {
        this.webClient = webClientBuilder.baseUrl(backendInternalUrl).build();
        this.internalToken = internalToken;
    }

    public void forward(String type, JsonNode rawBody) {
        try {
            webClient.post()
                    .uri("/internal/haysell/events")
                    .header("X-Internal-Token", internalToken)
                    .bodyValue(Map.of("type", type, "payload", rawBody))
                    .retrieve()
                    .toBodilessEntity()
                    .timeout(Duration.ofSeconds(10))
                    .block();
        } catch (RuntimeException e) {
            log.error("Failed to forward Haysell event (type={}) to backend", type, e);
        }
    }
}
