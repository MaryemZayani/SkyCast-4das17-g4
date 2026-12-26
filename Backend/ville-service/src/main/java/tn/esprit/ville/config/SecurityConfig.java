package tn.esprit.ville.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;
import java.util.Map;

// Sécurité de ville-service avec Keycloak (atelier Sécurité de MS, étape 4)
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Swagger et Actuator restent ouverts
                        .requestMatchers("/actuator/**", "/swagger-ui.html",
                                "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        // Lecture ouverte à tous : visiteurs et autres microservices
                        .requestMatchers(HttpMethod.GET, "/api/villes/**",
                                "/api/regions/**", "/api/pays/**").permitAll()
                        // Toutes les autres requêtes demandent un token
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter())));

        return http.build();
    }

    // Lit les rôles dans le token (resource_access -> apiGateway -> roles)
    // et les transforme pour Spring : admin -> ROLE_admin, user -> ROLE_user
    @Bean
    @SuppressWarnings("unchecked")
    public JwtAuthenticationConverter jwtConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> resourceAccess = jwt.getClaim("resource_access");

            // Aucun rôle pour le client apiGateway
            if (resourceAccess == null || resourceAccess.get("apiGateway") == null) {
                return List.of();
            }

            Map<String, List<String>> client =
                    (Map<String, List<String>>) resourceAccess.get("apiGateway");

            return client.get("roles").stream()
                    .<GrantedAuthority>map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                    .toList();
        });
        return converter;
    }
}
