
package tn.esprit.ville;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class VilleHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {

        return Health.up()
                .withDetail("service", "Ville Service")
                .withDetail("message", "Le microservice Ville fonctionne correctement")
                .build();
    }
}
