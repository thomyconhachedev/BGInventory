package bd.inventory.salidas.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
public class ProveedoresClient {

    @Value("${internal.api.key}")
    private String apiKey;

    private final WebClient webClient;

    public ProveedoresClient(WebClient.Builder builder, @Value("${ms.proveedores.url}") String baseUrl) {
        this.webClient = builder.baseUrl(baseUrl).build();
    }

    public boolean buscarProveedor(Long idProv){
        try {
            webClient.get()
                    .uri("/api/v1/proveedores/buscarId/{id}", idProv)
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
