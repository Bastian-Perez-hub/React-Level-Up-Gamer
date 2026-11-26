package cl.levelupgamer.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Habilita el botón "Authorize" de Swagger para pegar el token JWT.
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI configuracionOpenApi() {
        return new OpenAPI()
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token entregado por POST /api/auth/login (equipo) o "
                                        + "POST /api/clientes/login (clientes)")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
