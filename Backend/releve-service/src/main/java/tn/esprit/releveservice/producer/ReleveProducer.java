package tn.esprit.releveservice.producer;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.stereotype.Service;
import tn.esprit.releveservice.config.RabbitMQConfig;
import tn.esprit.releveservice.event.ReleveCreatedEvent;

@Service
public class ReleveProducer {

    private final RabbitTemplate rabbitTemplate;
    private final JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();

    public ReleveProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publierReleveCree(ReleveCreatedEvent event) {
        Message message = converter.toMessage(event, new MessageProperties());
        rabbitTemplate.send(RabbitMQConfig.RELEVE_QUEUE, message);
        System.out.println("[PRODUCER] RELEVE_CREATED envoyé à RabbitMQ : " + event);
    }
}