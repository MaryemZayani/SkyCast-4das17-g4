package tn.esprit.skycast.stationservice.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.skycast.stationservice.domain.Station;
import tn.esprit.skycast.stationservice.repository.StationRepository;
import tn.esprit.skycast.stationservice.service.IStationService;
import tn.esprit.skycast.stationservice.exception.ResourceNotFoundException;
import tn.esprit.skycast.stationservice.producer.StationProducer;
import tn.esprit.skycast.stationservice.feignClient.VilleClient;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StationServiceImpl implements IStationService {

    private final StationRepository stationRepository;
    private final StationProducer stationProducer;
    private final VilleClient villeClient;

    @Override
    public Station addStation(Station station) {

        // Communication synchrone via OpenFeign
        villeClient.findById(station.getVilleId());

        station.setId(null);

        Station savedStation = stationRepository.save(station);

        // Communication asynchrone via RabbitMQ
        String message = "Nouvelle station créée : "
                + savedStation.getNom()
                + " | Ville ID : "
                + savedStation.getVilleId();

        stationProducer.envoyerNotificationVille(message);

        return savedStation;
    }

    @Override
    public List<Station> getAllStations() {
        return stationRepository.findAll();
    }

    @Override
    public Station getStationById(Long id) {

        return stationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Station introuvable"));
    }

    @Override
    public Station updateStation(Long id, Station station) {

        Station existingStation = getStationById(id);

        // Communication synchrone via OpenFeign
        villeClient.findById(station.getVilleId());

        existingStation.setNom(station.getNom());
        existingStation.setVilleId(station.getVilleId());
        existingStation.setLatitude(station.getLatitude());
        existingStation.setLongitude(station.getLongitude());
        existingStation.setAltitude(station.getAltitude());
        existingStation.setEtat(station.getEtat());

        Station updatedStation = stationRepository.save(existingStation);

        // Communication asynchrone via RabbitMQ
        String message = "Station modifiée : "
                + updatedStation.getNom()
                + " | Ville ID : "
                + updatedStation.getVilleId();

        stationProducer.envoyerNotificationVille(message);

        return updatedStation;
    }

    @Override
    public void deleteStation(Long id) {

        Station station = getStationById(id);

        stationRepository.delete(station);

        String message = "Station supprimée : "
                + station.getNom()
                + " | Ville ID : "
                + station.getVilleId();

        stationProducer.envoyerNotificationVille(message);
    }
}