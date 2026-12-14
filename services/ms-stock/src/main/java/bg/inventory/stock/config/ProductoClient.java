package bg.inventory.stock.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class ProductoClient {

    @Value("${internal.api.key}")
    private String apiKey;

    private final WebClient webClient;

    public ProductoClient(WebClient.Builder builder,
                          @Value("${ms.productos.url:http://localhost:8084}") String productosUrl){
        this.webClient = builder
                .baseUrl(productosUrl)
                .build();
    }

    public boolean existeProductoId(Long id) {
        try {
            webClient.get()
                    .uri("/api/v1/productos/buscarId/{id}", id)
                    .header("X-Internal-Key", apiKey)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
            return true;

        } catch (Exception e) {
            return false;
        }
    }
}
