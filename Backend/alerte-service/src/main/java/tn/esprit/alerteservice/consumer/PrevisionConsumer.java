package tn.esprit.alerteservice.consumer;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.alerteservice.config.RabbitMQConfig;
import tn.esprit.alerteservice.event.PrevisionEvent;
import tn.esprit.alerteservice.event.ReleveCreatedEvent;
import tn.esprit.alerteservice.service.EvaluationRegleService;

@Service
@RequiredArgsConstructor
public class PrevisionConsumer {

    private final EvaluationRegleService evaluationRegleService;

    @RabbitListener(queues = RabbitMQConfig.PREVISION_QUEUE)
    public void recevoirPrevision(PrevisionEvent event) {
        System.out.println("[CONSUMER] PREVISION reçue : " + event);
        evaluationRegleService.evaluer(new ReleveCreatedEvent(
                event.previsionId(), event.villeId(), null, event.mesures()));
    }
}