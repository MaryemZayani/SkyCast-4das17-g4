package tn.esprit.alerteservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String ALERTE_QUEUE = "alerteQueue";
    public static final String RELEVE_QUEUE = "releveQueue";
    public static final String PREVISION_QUEUE = "previsionQueue";

    // Alerte -> Ville : "ID_VILLE;NIVEAU" en texte (declaree aussi par ville-service)
    public static final String ALERTE_VILLE_QUEUE = "alerte_ville_queue";

    // Ville -> Alerte : "AJOUT;id;nom", "MODIFICATION;id;nom", "SUPPRESSION;id;nom" en texte
    public static final String VILLE_ALERTE_QUEUE = "ville_alerte_queue";

    @Bean
    public Queue alerteQueue() {
        return new Queue(ALERTE_QUEUE, true);
    }

    @Bean
    public Queue releveQueue() {
        return new Queue(RELEVE_QUEUE, true);
    }

    @Bean
    public Queue previsionQueue() {
        return new Queue(PREVISION_QUEUE, true);
    }

    @Bean
    public Queue alerteVilleQueue() {
        return new Queue(ALERTE_VILLE_QUEUE, true);
    }

    @Bean
    public Queue villeAlerteQueue() {
        return new Queue(VILLE_ALERTE_QUEUE, true);
    }

    // Spring Boot 4 = Jackson 3
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}