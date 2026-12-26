package tn.esprit.previsionservice.client;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public class TokenFeignConfig {

    @Bean
    public RequestInterceptor tokenInterceptor() {
        return template -> {
            Authentication auth =
                    SecurityContextHolder.getContext().getAuthentication();
            if (auth instanceof JwtAuthenticationToken jwt) {
                template.header("Authorization",
                        "Bearer " + jwt.getToken().getTokenValue());
            }
        };
    }
}