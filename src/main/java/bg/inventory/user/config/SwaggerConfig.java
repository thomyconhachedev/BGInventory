package bg.inventory.user.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BG INVENTORY")
                        .version("1.0")
                        .description("Usuarios api")
                        .contact(new Contact()
                                .name("BG TEAM")
                                .email("th.martinezb@duocuc.cl")));
    }
}
