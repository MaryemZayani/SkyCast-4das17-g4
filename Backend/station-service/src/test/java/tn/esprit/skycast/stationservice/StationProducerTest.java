package tn.esprit.skycast.stationservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tn.esprit.skycast.stationservice.producer.StationProducer;

@SpringBootTest
class StationProducerTest {

    @Autowired
    private StationProducer stationProducer;

    @Test
    void testEnvoiVersVille() {

        stationProducer.envoyerNotificationVille(
                "Test RabbitMQ : nouvelle station crée"
        );
    }
}