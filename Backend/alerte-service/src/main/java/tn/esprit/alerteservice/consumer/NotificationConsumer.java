package tn.esprit.alerteservice.consumer;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.alerteservice.config.RabbitMQConfig;
import tn.esprit.alerteservice.event.AlerteCreatedEvent;
import tn.esprit.alerteservice.service.NotificationService;

@Service
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationService notificationService;

    @RabbitListener(queues = RabbitMQConfig.ALERTE_QUEUE)
    public void recevoirAlerte(AlerteCreatedEvent event) {
        System.out.println("===========================");
        System.out.println("   NOUVELLE NOTIFICATION   ");
        System.out.println("===========================");
        System.out.println(event.niveau() + " " + event.type() + " - " + event.message());
        System.out.println("===========================");

        int nb = notificationService.notifierAbonnes(event);
        System.out.println("[CONSUMER] " + nb + " abonné(s) notifié(s) pour la ville " + event.villeId());
    }
}