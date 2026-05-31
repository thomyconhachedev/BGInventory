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

    public BodegaClient(WebClient.Builder builder){
        this.webClient = builder
                .baseUrl("http://localhost:8086")
                .build();
    }

    public boolean existeBodegaId(Long id){
        try {
            Object prod = webClient.get()
                    .uri("/api/v1/bodegas/obtenerId/" + id)
                    .header("X-Internal-Key", apiKey)
                    .retrieve()
                    .onStatus(
                            status -> status.value() == 404,
                            clientResponse -> Mono.error(new RuntimeException("No encontrado"))
                    )
                    .bodyToMono(Object.class)
                    .block();
            return true;
        }catch(Exception e){
            return false;
        }
    }

}
