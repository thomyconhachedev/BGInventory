package bg.inventory.reportes.client;

import bg.inventory.reportes.dto.reponse.ReporteStockResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class StockClient {

    @Value("${internal.api.key}")
    private String apiKey;

    private final RestClient restClient;

    public StockClient(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("http://localhost:8083")
                .build();
    }
    public List<ReporteStockResponse> reporteStock(){
        return restClient.get()
                .uri("/api/v1/stock/allStock")
                .header("X-Internal-Key", apiKey)
                .retrieve()
                .body(new ParameterizedTypeReference<List<ReporteStockResponse>>() {});
    }
}