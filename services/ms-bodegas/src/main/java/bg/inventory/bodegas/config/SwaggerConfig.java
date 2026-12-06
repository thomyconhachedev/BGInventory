package bg.inventory.bodegas.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI bodegasOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MS Bodegas API")
                        .description("Microservicio de gestión de bodegas del sistema BGInventory")
                        .version("v1.0"));
    }
}