package tn.esprit.alerteservice.consumer;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.alerteservice.config.RabbitMQConfig;
import tn.esprit.alerteservice.event.ReleveCreatedEvent;
import tn.esprit.alerteservice.service.EvaluationRegleService;

@Service
@RequiredArgsConstructor
public class ReleveConsumer {

    private final EvaluationRegleService evaluationRegleService;

    @RabbitListener(queues = RabbitMQConfig.RELEVE_QUEUE)
    public void recevoirReleve(ReleveCreatedEvent event) {
        System.out.println("[CONSUMER] RELEVEE_CREATED reçu : " + event);
        evaluationRegleService.evaluer(event);
    }
}