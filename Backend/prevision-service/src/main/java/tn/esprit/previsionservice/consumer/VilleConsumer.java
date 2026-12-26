package tn.esprit.previsionservice.consumer;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.previsionservice.config.RabbitMQConfig;
import tn.esprit.previsionservice.services.PrevisionService;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class VilleConsumer {

    private final PrevisionService previsionService;

    // Message reçu : ACTION;idVille;nomVille
    @RabbitListener(queues = RabbitMQConfig.VILLE_PREVISION_QUEUE,
            containerFactory = "texteListenerFactory")
    public void recevoirVille(Message message) {
        String texte = new String(message.getBody(), StandardCharsets.UTF_8)
                .replace("\"", "");
        System.out.println("[CONSUMER] Message reçu de ville-service : " + texte);

        String[] parties = texte.split(";");
        if (parties.length < 2 || parties[1].isBlank()) {
            System.out.println("[CONSUMER] Message ignoré : format inconnu");
            return;
        }
        if ("SUPPRESSION".equals(parties[0])) {
            int nombre = previsionService.supprimerParVille(parties[1]);
            System.out.println("[CONSUMER] " + nombre + " prévision(s) supprimée(s)");
        }
    }
}