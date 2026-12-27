"""Rassemble les quatre analyses. C'est aussi le contenu enregistré dans un rapport."""

from . import alertes, precision, stations, temperatures

# Données à lire pour chaque analyse
BESOINS = {
    "temperatures": ["villes", "stations", "releves"],
    "precision": ["villes", "stations", "releves", "previsions"],
    "alertes": ["villes", "alertes"],
    "stations": ["villes", "stations", "releves"],
}
ANALYSES = {
    "temperatures": temperatures.analyser,
    "precision": precision.analyser,
    "alertes": alertes.analyser,
    "stations": stations.analyser,
}


def besoins(noms):
    return sorted({besoin for nom in noms for besoin in BESOINS[nom]})


def entete(tables):
    filtres = tables.filtres
    return {
        "debut": filtres.debut.isoformat(),
        "fin": filtres.fin.isoformat(),
        "villeId": filtres.ville_id or None,
        "ville": tables.nom_ville(filtres.ville_id) if filtres.ville_id else "Toutes les villes",
        "stationId": filtres.station_id,
        "station": (
            tables.nom_station(filtres.station_id)
            if filtres.station_id is not None
            else "Toutes les stations"
        ),
    }


def construire(tables, noms=tuple(ANALYSES)):
    return {
        "filtres": entete(tables),
        "avertissements": tables.avertissements,
        **{nom: ANALYSES[nom](tables) for nom in noms},
    }
