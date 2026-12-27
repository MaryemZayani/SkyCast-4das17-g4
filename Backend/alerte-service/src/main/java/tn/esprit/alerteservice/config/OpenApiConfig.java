package tn.esprit.alerteservice.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI alerteOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("SkyCast - Alerte Service").version("1.0"))
                // "/" : les essais depuis Swagger passent par la Gateway
                .servers(List.of(new Server().url("/")))
                // Bouton "Authorize" : le jeton Keycloak est envoye avec chaque requete
                .components(new Components().addSecuritySchemes("bearer",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearer"));
    }

    // Ajoute a chaque endpoint les codes de retour qu'il peut vraiment renvoyer
    @Bean
    OpenApiCustomizer codesDeRetour() {
        return api -> api.getPaths().forEach((chemin, item) -> item.readOperationsMap().forEach((methode, operation) -> {
            ApiResponses reponses = operation.getResponses();
            String verbe = methode.name();

            // Succes : 201 pour une creation, 204 pour une suppression
            if (verbe.equals("POST")) {
                ApiResponse ok = reponses.remove("200");
                reponses.addApiResponse("201", ok.description("Cree"));
            }
            if (verbe.equals("DELETE")) {
                reponses.remove("200");
                ajouter(reponses, "204", "Supprime");
            }

            // /actives est public : pas de 401 ni 403
            if (!chemin.equals("/api/alertes/actives")) {
                ajouter(reponses, "401", "Jeton absent ou invalide");
                ajouter(reponses, "403", "Role insuffisant");
            }
            if (verbe.equals("POST") || verbe.equals("PUT")) {
                ajouter(reponses, "400", "Donnees invalides");
            }
            if (chemin.contains("{id}")) {
                ajouter(reponses, "404", "Ressource introuvable");
            }
            if (verbe.equals("POST") && chemin.equals("/api/abonnements")) {
                ajouter(reponses, "409", "Abonnement deja existant ou aucune regle active");
            }
            if (verbe.equals("POST") && (chemin.equals("/api/abonnements") || chemin.equals("/api/alertes"))) {
                ajouter(reponses, "404", "Ville introuvable");
                ajouter(reponses, "503", "ville-service indisponible");
            }
        }));
    }

    private void ajouter(ApiResponses reponses, String code, String description) {
        reponses.addApiResponse(code, new ApiResponse().description(description));
    }
}
