"""Enchaîne les étapes : lire les services, préparer les tableaux, analyser."""

from .analyses import tableau_de_bord
from .analyses.tables import preparer
from .clients.services import collecter
from .erreurs import ServiceIndisponible


def calculer(jeton, filtres, noms=tuple(tableau_de_bord.ANALYSES)):
    donnees = collecter(jeton, tableau_de_bord.besoins(noms), filtres.station_id)
    if not donnees.lectures_reussies:
        raise ServiceIndisponible("Aucun service ne répond. " + " ".join(donnees.avertissements))
    return tableau_de_bord.construire(preparer(donnees, filtres), noms)
