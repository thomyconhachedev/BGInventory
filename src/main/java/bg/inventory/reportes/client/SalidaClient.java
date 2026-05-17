package bg.inventory.reportes.client;

import bg.inventory.reportes.dto.reponse.ReporteSalidaResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
@Component
public class SalidaClient {

    @Value("${internal.api.key}")
    private String apiKey;
    private final RestClient restClient;

    public SalidaClient(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("http://localhost:8089")
                .build();
    }
    public List<ReporteSalidaResponse> reporteSalida(){
        return restClient.get()
                .uri("/api/v1/salida/salidas")
                .header("X-Internal-Key", apiKey)
                .retrieve()
                .body(new ParameterizedTypeReference<List<ReporteSalidaResponse>>() {});
    }
}
