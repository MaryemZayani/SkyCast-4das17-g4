package tn.esprit.gatewayservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

// Securite de la Gateway avec Keycloak (atelier Keycloak Gateway, etape 4)
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity serverHttpSecurity) {
        return serverHttpSecurity.csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange -> exchange
                        .pathMatchers("/eureka/**").permitAll()

                        // Page Swagger de la Gateway
                        .pathMatchers("/swagger-ui.html", "/swagger-ui/**", "/webjars/**",
                                "/v3/api-docs/**", "/ville/v3/api-docs",
                                "/alerte/v3/api-docs", "/prevision/v3/api-docs",
                                "/releve/v3/api-docs", "/station/v3/api-docs",
                                "/rapport/v3/api-docs").permitAll()

                        // Lecture ouverte a tous (visiteurs). A garder avant la regle admin.
                        .pathMatchers(HttpMethod.GET, "/api/villes/**", "/api/regions/**", "/api/pays/**")
                        .permitAll()

                        // Ajout, modification et suppression : admin seulement
                        .pathMatchers("/api/villes/**", "/api/regions/**", "/api/pays/**")
                        .hasRole("admin")

                        // Lecture publique : alertes actives et previsions a 7 jours
                        .pathMatchers(HttpMethod.GET, "/api/alertes/actives",
                                "/api/previsions/ville/*/7jours").permitAll()

                        // Tout le reste : token valide obligatoire
                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter())))
                .build();
    }

    // Lit les roles dans le token (resource_access -> apiGateway -> roles)
    // et les transforme pour Spring : admin -> ROLE_admin, user -> ROLE_user
    @Bean
    @SuppressWarnings("unchecked")
    public ReactiveJwtAuthenticationConverter jwtConverter() {
        ReactiveJwtAuthenticationConverter converter = new ReactiveJwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> resourceAccess = jwt.getClaim("resource_access");

            // Aucun role pour le client apiGateway
            if (resourceAccess == null || resourceAccess.get("apiGateway") == null) {
                return Flux.empty();
            }

            Map<String, List<String>> client =
                    (Map<String, List<String>>) resourceAccess.get("apiGateway");

            return Flux.fromIterable(client.get("roles"))
                    .<GrantedAuthority>map(role -> new SimpleGrantedAuthority("ROLE_" + role));
        });
        return converter;
    }
}
