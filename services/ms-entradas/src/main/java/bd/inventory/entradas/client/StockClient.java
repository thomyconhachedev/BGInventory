package bd.inventory.entradas.client;

import bd.inventory.entradas.dto.request.UpdateStockRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class StockClient {

    @Value("${internal.api.key}")
    private String apiKey;

    private final WebClient webClient;

    public StockClient(WebClient.Builder builder,
                       @Value("${ms.stock.url:http://localhost:8083}") String stockUrl) {
        this.webClient = builder
                .baseUrl(stockUrl)
                .build();
    }

    public void updateStock(UpdateStockRequest request) {
        webClient.patch()
                .uri("/api/v1/stock/ajustar")
                .header("X-Internal-Key", apiKey)
                .bodyValue(request)
                .retrieve()
                .toBodilessEntity()
                .block(); // block() porque usamos programación imperativa
    }
}
