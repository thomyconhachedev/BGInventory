package bg.inventory.reportes.client;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {


    @Bean
    public OpenAPI categoriasOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MS Reportes API")
                        .description("Microservicio de gestión de reportes del sistema BGInventory")
                        .version("v1.0"));
    }
}