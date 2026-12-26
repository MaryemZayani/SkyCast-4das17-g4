package tn.esprit.alerteservice.producer;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import tn.esprit.alerteservice.config.RabbitMQConfig;
import tn.esprit.alerteservice.model.NiveauAlerte;

import java.nio.charset.StandardCharsets;

/** Envoie "ID_VILLE;NIVEAU" en TEXTE BRUT à ville-service (pas de guillemets JSON). */
@Service
@RequiredArgsConstructor
public class AlerteVilleProducer {

    private final RabbitTemplate rabbitTemplate;

    public void publierNiveau(String villeId, NiveauAlerte niveau) {
        String texte = villeId + ";" + niveau.name();

        MessageProperties props = new MessageProperties();
        props.setContentType(MessageProperties.CONTENT_TYPE_TEXT_PLAIN);
        props.setContentEncoding("UTF-8");

        rabbitTemplate.send(RabbitMQConfig.ALERTE_VILLE_QUEUE,
                new Message(texte.getBytes(StandardCharsets.UTF_8), props));
        System.out.println("[PRODUCER] niveau de la ville envoyé à ville-service : " + texte);
    }
}