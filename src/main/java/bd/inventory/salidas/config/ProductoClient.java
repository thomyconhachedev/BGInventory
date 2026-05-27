package bd.inventory.salidas.config; // o salidas.config según el MS

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
public class ProductoClient {

    @Value("${internal.api.key}")
    private String apiKey;

    private final WebClient webClient;

    public ProductoClient(WebClient.Builder builder, @Value("${ms.productos.url}") String baseUrl) {
        this.webClient = builder.baseUrl(baseUrl).build();
    }

    public boolean buscarProducto(Long idProd){
        try {
            webClient.get()
                    .uri("/api/v1/productos/buscarId/{id}", idProd)
                    .header("X-Internal-Key", apiKey)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
            return true;
        }catch (WebClientResponseException.NotFound e){
            return false;
        }
    }
}