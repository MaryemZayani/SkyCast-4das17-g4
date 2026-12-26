package tn.esprit.previsionservice.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.core.GrantedAuthority;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Garde les vrais codes d'erreur (404, 500...)
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**").permitAll()

                        // Prévisions
                        .requestMatchers(HttpMethod.GET, "/api/previsions/ville/*/7jours").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/previsions", "/api/previsions/**")
                        .hasAnyRole("admin", "user")
                        .requestMatchers(HttpMethod.POST, "/api/previsions", "/api/previsions/**")
                        .hasRole("admin")
                        .requestMatchers(HttpMethod.PUT, "/api/previsions", "/api/previsions/**")
                        .hasRole("admin")
                        .requestMatchers(HttpMethod.DELETE, "/api/previsions", "/api/previsions/**")
                        .hasRole("admin")

                        // Comparaisons
                        .requestMatchers(HttpMethod.GET, "/api/comparaisons", "/api/comparaisons/**")
                        .hasAnyRole("admin", "user")
                        .requestMatchers(HttpMethod.POST, "/api/comparaisons")
                        .hasAnyRole("admin", "user")
                        .requestMatchers("/api/comparaisons/**")
                        .hasRole("admin")

                        .anyRequest().denyAll()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(
                                jwtAuthenticationConverter()))
                );

        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {

            List<GrantedAuthority> authorities =
                    new ArrayList<>();

            Map<String, Object> resourceAccess =
                    jwt.getClaimAsMap("resource_access");

            if (resourceAccess != null) {

                Object client = resourceAccess.get("prevision-service");

                if (client instanceof Map<?, ?> clientAccess) {

                    Object roles = clientAccess.get("roles");

                    if (roles instanceof List<?> roleList) {

                        for (Object role : roleList) {
                            authorities.add(
                                    new SimpleGrantedAuthority("ROLE_" + role)
                            );
                        }
                    }
                }
            }

            return authorities;
        });

        return converter;
    }
}