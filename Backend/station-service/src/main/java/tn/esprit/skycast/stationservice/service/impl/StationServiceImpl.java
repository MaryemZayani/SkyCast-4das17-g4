package tn.esprit.skycast.stationservice.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.skycast.stationservice.domain.EtatStation;
import tn.esprit.skycast.stationservice.domain.Station;
import tn.esprit.skycast.stationservice.repository.StationRepository;
import tn.esprit.skycast.stationservice.service.IStationService;
import tn.esprit.skycast.stationservice.exception.ResourceNotFoundException;
import tn.esprit.skycast.stationservice.producer.StationProducer;
import tn.esprit.skycast.stationservice.feignClient.VilleClient;

import java.util.List;
import java.util.Objects;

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
        System.out.println("Nouvelle station créée : " + savedStation.getNom());
        notifierVille(savedStation.getVilleId());

        return savedStation;
    }

    @Override
    public List<Station> getAllStations() {
        return stationRepository.findAll();
    }

    @Override
    public List<Station> getStationsByVilleId(String villeId) {
        return stationRepository.findByVilleId(villeId);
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
        String ancienneVilleId = existingStation.getVilleId();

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
        System.out.println("Station modifiée : " + updatedStation.getNom());

        if (!Objects.equals(ancienneVilleId, updatedStation.getVilleId())) {
            notifierVille(ancienneVilleId);
        }
        notifierVille(updatedStation.getVilleId());

        return updatedStation;
    }

    @Override
    public void deleteStation(Long id) {

        Station station = getStationById(id);

        stationRepository.delete(station);

        System.out.println("Station supprimée : " + station.getNom());
        notifierVille(station.getVilleId());
    }

    private void notifierVille(String villeId) {
        long nombreStationsActives =
                stationRepository.countByVilleIdAndEtat(villeId, EtatStation.ACTIVE);

        String message = villeId + ";" + nombreStationsActives;
        stationProducer.envoyerNotificationVille(message);

        System.out.println("==============================");
        System.out.println("NOTIFICATION VILLE SERVICE");
        System.out.println("Ville ID : " + villeId);
        System.out.println("Nombre de stations actives : " + nombreStationsActives);
        System.out.println("==============================");
    }
}