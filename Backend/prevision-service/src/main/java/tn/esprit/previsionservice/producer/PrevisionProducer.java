package tn.esprit.previsionservice.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import tn.esprit.previsionservice.event.PrevisionEvent;
import tn.esprit.previsionservice.config.RabbitMQConfig;

@Service
public class PrevisionProducer {

    private final RabbitTemplate rabbitTemplate;

    public PrevisionProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerNotification(PrevisionEvent event) {

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.PREVISION_QUEUE,
                event
        );

        System.out.println("[PRODUCER] PREVISION envoyée : " + event);
    }
}