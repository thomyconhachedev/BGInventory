package bg.inventory.auth.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        SecurityScheme bearerScheme = new SecurityScheme()
                .name("bearerAuth")
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("Ingresa el token JWT obtenido en /login o /register");

        return new OpenAPI()
                .info(new Info()
                        .title("MS Auth")
                        .version("1.0.0")
                        .description("Servicio de autenticación y gestión de usuarios"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", bearerScheme));
    }
}