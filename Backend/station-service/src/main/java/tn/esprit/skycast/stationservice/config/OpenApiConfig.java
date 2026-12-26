
package tn.esprit.skycast.stationservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI stationOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("SkyCast - Station Service API")
                        .description("Gestion des stations meteorologiques et des capteurs")
                        .version("1.0"))
                .addServersItem(new Server()
                        .url("http://localhost:8080")
                        .description("API Gateway"))
                .addServersItem(new Server()
                        .url("http://localhost:8083")
                        .description("Station Service - Acces direct"));
    }
}
