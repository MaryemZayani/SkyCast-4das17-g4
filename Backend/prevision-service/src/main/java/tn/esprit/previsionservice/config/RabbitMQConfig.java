package tn.esprit.previsionservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.amqp.support.converter.SimpleMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String PREVISION_QUEUE = "previsionQueue";
    public static final String VILLE_PREVISION_QUEUE = "ville_prevision_queue";

    @Bean
    public Queue previsionQueue() {
        return new Queue(PREVISION_QUEUE, true);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public Queue villePrevisionQueue() {
        return new Queue(VILLE_PREVISION_QUEUE, true);
    }

    // ville-service envoie du texte simple, pas du JSON
    @Bean
    public SimpleRabbitListenerContainerFactory texteListenerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory =
                new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(new SimpleMessageConverter());
        return factory;
    }
}