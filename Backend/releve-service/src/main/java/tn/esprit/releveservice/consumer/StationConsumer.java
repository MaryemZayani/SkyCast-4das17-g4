package tn.esprit.releveservice.consumer;

import tn.esprit.releveservice.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class StationConsumer {

    @RabbitListener(queues = RabbitMQConfig.STATION_QUEUE)
    public void recevoirNotification(String message) {

        System.out.println("===========================");
        System.out.println("NOUVELLE NOTIFICATION STATION");
        System.out.println(message);
        System.out.println("===========================");
    }
}