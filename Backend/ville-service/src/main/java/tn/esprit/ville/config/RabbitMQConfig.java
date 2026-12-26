package tn.esprit.ville.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String ALERTE_VILLE_QUEUE = "alerte_ville_queue";
    public static final String STATION_VILLE_QUEUE = "station_ville_queue";

    @Bean
    public Queue alerteVilleQueue() {
        return new Queue(ALERTE_VILLE_QUEUE, true);
    }

    @Bean
    public Queue stationVilleQueue() {
        return new Queue(STATION_VILLE_QUEUE, true);
    }
}
