package tn.esprit.ville.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.ville.config.RabbitMQConfig;
import tn.esprit.ville.entity.NiveauAlerte;
import tn.esprit.ville.exception.ResourceNotFoundException;
import tn.esprit.ville.service.VilleService;

@Service
public class AlerteConsumer {

    private final VilleService villeService;

    public AlerteConsumer(VilleService villeService) {
        this.villeService = villeService;
    }

    @RabbitListener(queues = RabbitMQConfig.ALERTE_VILLE_QUEUE)
    public void recevoirNiveauAlerte(String message) {
        System.out.println("Message reçu depuis alerte-service : " + message);
        try {
            // Alerte envoie en JSON : le texte arrive avec des guillemets
            String[] parties = message.replace("\"", "").split(";");
            villeService.mettreAJourNiveauAlerte(
                    parties[0], NiveauAlerte.valueOf(parties[1]));
        } catch (ResourceNotFoundException | IllegalArgumentException
                 | ArrayIndexOutOfBoundsException e) {
            // Sans ce catch, RabbitMQ renverrait ce message sans fin
            System.out.println("Message ignoré : " + e.getMessage());
        }
    }
}
