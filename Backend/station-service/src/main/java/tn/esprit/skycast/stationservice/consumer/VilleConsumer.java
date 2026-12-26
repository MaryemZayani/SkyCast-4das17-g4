package tn.esprit.skycast.stationservice.consumer;

import tn.esprit.skycast.stationservice.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class VilleConsumer {

    @RabbitListener(queues = RabbitMQConfig.VILLE_QUEUE)
    public void recevoirNotification(String message) {

        System.out.println("===========================");
        System.out.println("    NOUVELLE NOTIFICATION   ");
        System.out.println("===========================");
        System.out.println(message);
        System.out.println("===========================");
    }
}