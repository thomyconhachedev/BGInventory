package bg.inventory.stock.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class BodegaClient {

    @Value("${internal.api.key}")
    private String apiKey;

    private final WebClient webClient;

    public BodegaClient(WebClient.Builder builder,
                        @Value("${ms.bodegas.url:http://localhost:8086}") String bodegasUrl){
        this.webClient = builder
                .baseUrl(bodegasUrl)
                .build();
    }

    public boolean existeBodegaId(Long id){
        try {
            webClient.get()
                    .uri("/api/v1/bodegas//buscarId/{id}", id)
                    .header("X-Internal-Key", apiKey)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
            return true;
        }catch(Exception e){
            return false;
        }
    }
}
