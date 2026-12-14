package bg.inventory.reportes.client;

import bg.inventory.reportes.dto.reponse.ReporteStockResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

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
    public List<ReporteStockResponse> reporteStock() {
        return webClient.get()
                .uri("/api/v1/stock/allStock")
                .header("X-Internal-Key", apiKey)
                .retrieve()
                .bodyToFlux(ReporteStockResponse.class) // Flux para listas
                .collectList()
                .block();
    }
}