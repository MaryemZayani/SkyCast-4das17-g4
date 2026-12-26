package tn.esprit.skycast.stationservice.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class StationProducer {

    private final RabbitTemplate rabbitTemplate;

    public StationProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerNotificationVille(String message) {

        rabbitTemplate.convertAndSend("station_ville_queue", message);
        System.out.println("Notification envoyée à Ville : " + message);
    }

    public void envoyerNotificationReleve(String message) {

        rabbitTemplate.convertAndSend("stationReleveQueue", message);

        System.out.println("Notification envoyée à Relevé : " + message);
    }
}