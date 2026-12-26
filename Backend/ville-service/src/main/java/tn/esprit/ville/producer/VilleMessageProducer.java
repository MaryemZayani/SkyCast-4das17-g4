
package tn.esprit.ville.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class VilleMessageProducer {


    private final RabbitTemplate rabbitTemplate;

    public VilleMessageProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerNotification(String message) {
        // Un envoi par service qui écoute : station, puis prévision
        rabbitTemplate.convertAndSend("ville_queue", message);
        rabbitTemplate.convertAndSend("ville_prevision_queue", message);

        System.out.println("Notification envoyée à RabbitMQ : " + message);
    }
}
