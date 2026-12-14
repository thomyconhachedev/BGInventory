package bg.inventory.reportes.client;

import bg.inventory.reportes.dto.reponse.ReporteSalidaResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
@Component
public class SalidaClient {

    @Value("${internal.api.key}")
    private String apiKey;
    private final WebClient webClient;

    public SalidaClient(WebClient.Builder builder,
                        @Value("${ms.salidas.url:http://localhost:8089}") String salidasUrl) {
        this.webClient = builder
                .baseUrl(salidasUrl)
                .build();
    }
    public List<ReporteSalidaResponse> reporteSalida() {
        return webClient.get()
                .uri("/api/v1/salida/salidas")
                .header("X-Internal-Key", apiKey)
                .retrieve()
                .bodyToFlux(ReporteSalidaResponse.class)
                .collectList()
                .block();
    }
}
