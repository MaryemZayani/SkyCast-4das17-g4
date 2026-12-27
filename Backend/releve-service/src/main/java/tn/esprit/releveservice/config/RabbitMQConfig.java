package tn.esprit.releveservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String STATION_QUEUE = "stationReleveQueue";
    public static final String RELEVE_QUEUE = "releveQueue";

    @Bean
    public Queue stationQueue() {
        return new Queue(STATION_QUEUE, true);
    }
    @Bean
    public Queue releveQueue() {
        return new Queue(RELEVE_QUEUE, true);
    }

}