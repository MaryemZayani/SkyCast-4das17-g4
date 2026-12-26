package tn.esprit.ville.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI villeServiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Ville Service API")
                        .description("API REST de gestion des pays, régions et villes")
                        .version("1.0.0"));
    }
}