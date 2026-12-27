"""Activité des stations : qui envoie des relevés, et qui s'est tu."""

from .tables import arrondi

ETATS = ["ACTIVE", "INACTIVE", "MAINTENANCE"]


def analyser(tables):
    lignes = []
    par_station = dict(list(tables.releves.groupby("stationId")))

    for station in tables.stations.sort_values("nom").to_dict("records"):
        releves = par_station.get(station["id"])
        jours_actifs = 0 if releves is None else releves["jour"].nunique()
        lignes.append(
            {
                "stationId": int(station["id"]),
                "station": station["nom"],
                "ville": tables.nom_ville(station["villeId"]),
                "etat": station["etat"],
                "nombreReleves": 0 if releves is None else len(releves),
                "joursActifs": jours_actifs,
                # Part des jours de la période avec au moins un relevé
                "tauxActivite": arrondi(jours_actifs / tables.filtres.nombre_jours * 100),
                "dernierReleve": None if releves is None else releves["dateReleve"].max(),
                # Une station active qui n'envoie rien a peut-être un problème
                "silencieuse": station["etat"] == "ACTIVE" and releves is None,
            }
        )

    return {
        "global": {
            "total": len(lignes),
            "parEtat": {etat: sum(ligne["etat"] == etat for ligne in lignes) for etat in ETATS},
            "nombreReleves": sum(ligne["nombreReleves"] for ligne in lignes),
            "silencieuses": sum(ligne["silencieuse"] for ligne in lignes),
        },
        "detail": lignes,
    }
