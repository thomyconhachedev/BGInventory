package bd.inventory.salidas.config;

import bd.inventory.salidas.dto.request.UpdateStockRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class StockClient {

    @Value("${internal.api.key}")
    private String apiKey;

    private final WebClient webClient;

    public StockClient(WebClient.Builder builder) {
        this.webClient = builder
                .baseUrl("http://localhost:8083")
                .build();
    }

    public void updateStock(UpdateStockRequest request) {
        webClient.patch()
                .uri("/api/v1/stock/ajustar")
                .header("X-Internal-Key", apiKey)
                .bodyValue(request)
                .retrieve()
                .toBodilessEntity()
                .block();
    }
    public int obtenerStock(Long idProd, Long idBod) {
        Integer stock = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/v1/stock")
                        .queryParam("idProd", idProd)
                        .queryParam("idBod", idBod)
                        .build()
                )
                .header("X-Internal-Key", apiKey)
                .retrieve()
                .bodyToMono(Integer.class)
                .block();
        if (stock == null) {
            throw new IllegalStateException("No se pudo obtener el stock");
        }
        return stock;
    }
}
