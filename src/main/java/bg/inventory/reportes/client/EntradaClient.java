package bg.inventory.reportes.client;

import bg.inventory.reportes.dto.reponse.ReporteEntradaResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class EntradaClient {

    @Value("${internal.api.key}")
    private String apiKey;
    private final RestClient restClient;

    public EntradaClient(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("http://localhost:8088")
                .build();
    }
    public List<ReporteEntradaResponse> reporteEntrada(){
        return restClient.get()
                .uri("/api/v1/entrada/entradas")
                .header("X-Internal-Key", apiKey)
                .retrieve()
                .body(new ParameterizedTypeReference<List<ReporteEntradaResponse>>() {});
    }
}