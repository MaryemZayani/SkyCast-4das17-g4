package tn.esprit.skycast.stationservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String VILLE_QUEUE = "ville_queue";
    @Bean
    public Queue villeQueue() {
        return new Queue(VILLE_QUEUE, true);
    }
}