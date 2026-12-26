package tn.esprit.alerteservice.consumer;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.alerteservice.config.RabbitMQConfig;
import tn.esprit.alerteservice.service.AbonnementAlerteService;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class VilleConsumer {

    private final AbonnementAlerteService abonnementService;

    // Le message de ville-service est du texte brut : on lit le corps directement
    @RabbitListener(queues = RabbitMQConfig.VILLE_ALERTE_QUEUE)
    public void recevoirEvenementVille(Message message) {
        String texte = new String(message.getBody(), StandardCharsets.UTF_8).replace("\"", "");
        System.out.println("[CONSUMER] evenement ville reçu : " + texte);

        String[] parties = texte.split(";");
        if (parties.length >= 2 && "SUPPRESSION".equals(parties[0])) {
            abonnementService.supprimerParVille(parties[1]);
        }
    }
}