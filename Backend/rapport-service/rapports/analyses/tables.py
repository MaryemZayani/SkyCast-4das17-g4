"""Transforme les JSON des services en tableaux pandas, reliés entre eux et filtrés."""

from dataclasses import dataclass, field
from datetime import date, timedelta

import numpy as np
import pandas as pd

VILLE_INCONNUE = "Ville inconnue"
TEMPERATURE_POSSIBLE = (-60, 60)


@dataclass(frozen=True)
class Filtres:
    debut: date
    fin: date
    ville_id: str = ""
    station_id: int | None = None

    @property
    def nombre_jours(self):
        return (self.fin - self.debut).days + 1

    @property
    def jours(self):
        return [self.debut + timedelta(days=i) for i in range(self.nombre_jours)]


@dataclass
class Tables:
    filtres: Filtres
    villes: pd.DataFrame
    stations: pd.DataFrame
    releves: pd.DataFrame
    previsions: pd.DataFrame
    alertes: pd.DataFrame
    avertissements: list = field(default_factory=list)

    def nom_ville(self, ville_id):
        noms = dict(zip(self.villes["id"], self.villes["nom"]))
        return noms.get(ville_id, VILLE_INCONNUE)

    def nom_station(self, station_id):
        noms = dict(zip(self.stations["id"], self.stations["nom"]))
        return noms.get(station_id, f"Station {station_id}")


def _tableau(lignes, colonnes):
    """Garantit les colonnes attendues, même si la liste est vide."""
    return pd.DataFrame(lignes or [], columns=colonnes)


def _jour(colonne):
    """Date du jour, à partir d'une date ou d'une date et heure ISO."""
    return pd.to_datetime(colonne, errors="coerce", format="ISO8601").dt.date


def _dans_la_periode(jours, filtres):
    # Une date absente donne False
    return jours.map(lambda j: isinstance(j, date) and not pd.isna(j)
                     and filtres.debut <= j <= filtres.fin).astype(bool)


def preparer(donnees, filtres):
    avertissements = list(donnees.avertissements)

    villes = _tableau(donnees.villes, ["id", "nom"])
    stations = _tableau(donnees.stations, ["id", "nom", "villeId", "etat"])
    stations["id"] = pd.to_numeric(stations["id"])

    # Un relevé ne connaît que sa station : la ville vient du service Stations
    releves = _tableau(donnees.releves, ["id", "dateReleve", "temperature", "humidite", "stationId"])
    releves["temperature"] = pd.to_numeric(releves["temperature"], errors="coerce")
    releves["stationId"] = pd.to_numeric(releves["stationId"])
    releves["jour"] = _jour(releves["dateReleve"])
    ville_de_station = dict(zip(stations["id"], stations["villeId"]))
    releves["villeId"] = releves["stationId"].map(lambda s: ville_de_station.get(s, "")).astype(object)

    previsions = _tableau(
        donnees.previsions,
        ["id", "datePrevision", "temperatureMin", "temperatureMax", "condition", "villeId"],
    )
    previsions["jour"] = _jour(previsions["datePrevision"])

    alertes = _tableau(
        donnees.alertes,
        ["id", "type", "niveau", "statut", "villeId", "stationId", "dateDebut", "dateFin"],
    )
    alertes["jour"] = _jour(alertes["dateDebut"])

    # ----- Filtres : période, puis ville, puis station -----
    releves = releves[_dans_la_periode(releves["jour"], filtres)]
    previsions = previsions[_dans_la_periode(previsions["jour"], filtres)]
    alertes = alertes[_dans_la_periode(alertes["jour"], filtres)]

    if filtres.ville_id:
        stations = stations[stations["villeId"] == filtres.ville_id]
        releves = releves[releves["villeId"] == filtres.ville_id]
        previsions = previsions[previsions["villeId"] == filtres.ville_id]
        alertes = alertes[alertes["villeId"] == filtres.ville_id]

    if filtres.station_id is not None:
        ville = ville_de_station.get(filtres.station_id)
        stations = stations[stations["id"] == filtres.station_id]
        releves = releves[releves["stationId"] == filtres.station_id]
        # Une prévision concerne une ville : on garde celles de la ville de la station
        previsions = previsions[previsions["villeId"] == ville]
        alertes = alertes[pd.to_numeric(alertes["stationId"], errors="coerce") == filtres.station_id]

    # Une valeur impossible vient d'un capteur en panne : elle fausserait les moyennes
    minimum, maximum = TEMPERATURE_POSSIBLE
    impossible = (releves["temperature"] < minimum) | (releves["temperature"] > maximum)
    if impossible.any():
        avertissements.append(
            f"{int(impossible.sum())} température(s) impossible(s) ignorée(s) "
            f"(hors de {minimum} à {maximum} °C)."
        )
        releves = releves.copy()
        releves.loc[impossible, "temperature"] = np.nan

    return Tables(filtres, villes, stations, releves, previsions, alertes, avertissements)


def arrondi(valeur, decimales=1):
    """Nombre pour le JSON. Une moyenne sans donnée vaut None, pas 0."""
    if valeur is None or pd.isna(valeur):
        return None
    return round(float(valeur), decimales)
