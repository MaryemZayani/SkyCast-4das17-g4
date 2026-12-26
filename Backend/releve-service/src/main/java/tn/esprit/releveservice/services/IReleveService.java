package tn.esprit.releveservice.services;

import tn.esprit.releveservice.entities.Releve;

import java.util.List;

public interface IReleveService {

    Releve ajouter(Releve releve);

    Releve modifier(Long id, Releve releve);

    void supprimer(Long id);

    Releve consulter(Long id);

    List<Releve> consulterTous();

    List<Releve> consulterParStationId(Long stationId);
}
