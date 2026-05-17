package bd.inventory.entradas.client;

import bd.inventory.entradas.dto.request.UpdateStockRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class StockClient {

    @Value("${internal.api.key}")
    private String apiKey;

    private final RestClient restClient;

    public StockClient(RestClient.Builder builder){
        this.restClient = builder
                .baseUrl("http://localhost:8083")
                .build();
    }

    public void updateStock(UpdateStockRequest request){
        restClient.patch()
                .uri("/api/v1/stock/ajustar")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .header("X-Internal-Key", apiKey)
                .retrieve()
                .toBodilessEntity();
    }

}
