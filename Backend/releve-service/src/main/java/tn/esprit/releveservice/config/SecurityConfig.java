package tn.esprit.releveservice.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Garde les vrais codes d'erreur (404, 503...)
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        // Public
                        .requestMatchers("/actuator/**", "/v3/api-docs/**",
                                "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers(HttpMethod.GET, "/releves/instance").permitAll()
                        // Lecture : user et admin
                        .requestMatchers(HttpMethod.GET, "/releves/**", "/resumes-journaliers/**")
                        .hasAnyRole("USER", "ADMIN")
                        // Ajout, modification, suppression : admin
                        .requestMatchers("/releves/**", "/resumes-journaliers/**")
                        .hasRole("ADMIN")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakConverter())));
        return http.build();
    }

    private JwtAuthenticationConverter keycloakConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(this::extraireRoles);
        return converter;
    }

    // Transforme les rôles Keycloak (admin, user) en ROLE_ADMIN, ROLE_USER
    private Collection<GrantedAuthority> extraireRoles(Jwt jwt) {
        Set<GrantedAuthority> roles = new HashSet<>();
        // Rôles du realm
        ajouterRoles(jwt.getClaimAsMap("realm_access"), roles);
        // Rôles du client releve-service
        Map<String, Object> clients = jwt.getClaimAsMap("resource_access");
        if (clients != null && clients.get("releve-service") instanceof Map<?, ?> client) {
            ajouterRoles(client, roles);
        }
        return roles;
    }

    private void ajouterRoles(Map<?, ?> source, Set<GrantedAuthority> roles) {
        if (source != null && source.get("roles") instanceof Collection<?> noms) {
            noms.forEach(nom -> roles.add(
                    new SimpleGrantedAuthority("ROLE_" + nom.toString().toUpperCase())));
        }
    }
}