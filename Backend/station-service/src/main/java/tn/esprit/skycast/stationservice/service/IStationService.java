package tn.esprit.skycast.stationservice.service;

import tn.esprit.skycast.stationservice.domain.Station;
import java.util.List;

public interface IStationService {

    Station addStation(Station station);

    List<Station> getAllStations();

    List<Station> getStationsByVilleId(String villeId);

    Station getStationById(Long id);

    Station updateStation(Long id, Station station);

    void deleteStation(Long id);
}