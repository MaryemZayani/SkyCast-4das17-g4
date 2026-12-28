package tn.esprit.ville.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI villeServiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Ville Service API")
                        .description("API REST de gestion des pays, régions et villes")
                        .version("1.0.0"))
                // "/" : les essais passent par l'adresse de la page, donc par la Gateway
                .servers(List.of(new Server().url("/")))
                // Bouton "Authorize" : le token Keycloak est envoyé avec chaque requête
                .components(new Components().addSecuritySchemes("bearer",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearer"));
    }
}