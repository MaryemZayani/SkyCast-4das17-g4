package tn.esprit.ville.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.ville.config.RabbitMQConfig;
import tn.esprit.ville.exception.ResourceNotFoundException;
import tn.esprit.ville.service.VilleService;

@Service
public class StationConsumer {

    private final VilleService villeService;

    public StationConsumer(VilleService villeService) {
        this.villeService = villeService;
    }

    @RabbitListener(queues = RabbitMQConfig.STATION_VILLE_QUEUE)
    public void recevoirNbStations(String message) {
        System.out.println("Message reçu depuis station-service : " + message);
        try {
            String[] parties = message.replace("\"", "").split(";");
            villeService.mettreAJourNbStationsActives(
                    parties[0], Integer.parseInt(parties[1]));
        } catch (ResourceNotFoundException | IllegalArgumentException
                 | ArrayIndexOutOfBoundsException e) {
            // Sans ce catch, RabbitMQ renverrait ce message sans fin
            System.out.println("Message ignoré : " + e.getMessage());
        }
    }
}
