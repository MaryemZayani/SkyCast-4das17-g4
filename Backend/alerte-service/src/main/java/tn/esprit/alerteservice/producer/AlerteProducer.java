package tn.esprit.alerteservice.producer;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import tn.esprit.alerteservice.config.RabbitMQConfig;
import tn.esprit.alerteservice.event.AlerteCreatedEvent;

@Service
@RequiredArgsConstructor
public class AlerteProducer {

    private final RabbitTemplate rabbitTemplate;

    public void publierAlerteCreee(AlerteCreatedEvent event) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.ALERTE_QUEUE, event);
        System.out.println("[PRODUCER] ALERTE_CREATED envoyé à RabbitMQ : " + event);
    }
}