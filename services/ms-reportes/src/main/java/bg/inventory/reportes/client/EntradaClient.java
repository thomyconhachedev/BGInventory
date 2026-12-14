package bg.inventory.reportes.client;

import bg.inventory.reportes.dto.reponse.ReporteEntradaResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Component
public class EntradaClient {

    @Value("${internal.api.key}")
    private String apiKey;
    private final WebClient webClient;

    public EntradaClient(WebClient.Builder builder,
                         @Value("${ms.entradas.url:http://localhost:8088}") String entradasUrl) {
        this.webClient = builder
                .baseUrl(entradasUrl)
                .build();
    }
    public List<ReporteEntradaResponse> reporteEntrada() {
        return webClient.get()
                .uri("/api/v1/entrada/entradas")
                .header("X-Internal-Key", apiKey)
                .retrieve()
                .bodyToFlux(ReporteEntradaResponse.class) // Flux para listas
                .collectList()
                .block();
    }

}