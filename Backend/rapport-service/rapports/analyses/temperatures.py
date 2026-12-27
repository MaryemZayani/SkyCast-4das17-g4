"""Températures minimales, maximales et moyennes mesurées par les stations."""

from .tables import arrondi


def _resume(temperatures):
    return {
        "nombreMesures": int(temperatures.count()),
        "minimum": arrondi(temperatures.min()),
        "maximum": arrondi(temperatures.max()),
        "moyenne": arrondi(temperatures.mean()),
    }


def analyser(tables):
    mesures = tables.releves.dropna(subset=["temperature"])

    par_jour = [
        {"jour": jour.isoformat(), **_resume(groupe["temperature"])}
        for jour, groupe in mesures.groupby("jour", sort=True)
    ]
    par_ville = [
        {"villeId": ville_id or None, "ville": tables.nom_ville(ville_id), **_resume(groupe["temperature"])}
        for ville_id, groupe in mesures.groupby("villeId")
    ]
    par_station = [
        {
            "stationId": int(station_id),
            "station": tables.nom_station(int(station_id)),
            "ville": tables.nom_ville(groupe["villeId"].iloc[0]),
            **_resume(groupe["temperature"]),
        }
        for station_id, groupe in mesures.groupby("stationId")
    ]

    return {
        "global": _resume(mesures["temperature"]),
        "parJour": par_jour,
        "parVille": sorted(par_ville, key=lambda ligne: ligne["ville"]),
        "parStation": sorted(par_station, key=lambda ligne: ligne["station"]),
    }
