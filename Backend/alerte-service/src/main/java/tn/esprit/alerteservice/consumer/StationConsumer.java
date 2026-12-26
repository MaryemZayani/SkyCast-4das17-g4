package tn.esprit.alerteservice.consumer;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.alerteservice.model.StatutAlerte;
import tn.esprit.alerteservice.repository.AlerteRepository;

import java.nio.charset.StandardCharsets;

/** Station -> Alerte : reçoit "STATION_ID;ETAT" en texte (ex : "1;MAINTENANCE"). */
@Service
@RequiredArgsConstructor
public class StationConsumer {

    private final AlerteRepository alerteRepository;

    @RabbitListener(queuesToDeclare = @Queue("station_alerte_queue"))
    public void recevoirEtatStation(Message message) {
        String texte = new String(message.getBody(), StandardCharsets.UTF_8).replace("\"", "");
        System.out.println("[CONSUMER] STATION_STATE_CHANGED reçu : " + texte);

        String[] parties = texte.split(";");
        if (parties.length < 2 || "ACTIVE".equals(parties[1])) {
            return;
        }

        // Station hors service : on signale les alertes actives qui en dépendent
        long nb = alerteRepository.findByStatut(StatutAlerte.ACTIVE).stream()
                .filter(a -> a.getStationId() != null
                        && parties[0].equals(String.valueOf(a.getStationId())))
                .count();
        System.out.println("[ALERTE] Station " + parties[0] + " en état " + parties[1]
                + " : " + nb + " alerte(s) active(s) concernée(s)");
    }
}