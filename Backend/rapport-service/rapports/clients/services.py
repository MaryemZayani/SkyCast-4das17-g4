"""Lecture des cinq services métier, avec le token de l'utilisateur (comme OpenFeign)."""

import hashlib
import logging
from concurrent.futures import ThreadPoolExecutor
from dataclasses import dataclass, field

import requests
from django.conf import settings
from django.core.cache import cache

from . import eureka

journal = logging.getLogger("rapports")

NOMS = {
    "ville-service": "Villes",
    "station-service": "Stations",
    "releve-service": "Relevés",
    "prevision-service": "Prévisions",
    "alerte-service": "Alertes",
}


class ErreurService(Exception):
    def __init__(self, service, statut=None):
        self.service = service
        self.statut = statut
        super().__init__(f"{service} : {statut or 'ne répond pas'}")

    @property
    def message(self):
        nom = NOMS[self.service]
        if self.statut in (401, 403):
            return f"{nom} : votre compte n'a pas accès à ces données."
        if self.statut:
            return f"{nom} : le service a répondu avec l'erreur {self.statut}."
        return f"{nom} : le service ne répond pas."


@dataclass
class Donnees:
    villes: list = field(default_factory=list)
    stations: list = field(default_factory=list)
    releves: list = field(default_factory=list)
    previsions: list = field(default_factory=list)
    alertes: list = field(default_factory=list)
    avertissements: list = field(default_factory=list)
    lectures_reussies: int = 0


def lire(service, chemin, jeton):
    """GET sur un service. Essaie une autre instance si la première est tombée."""
    empreinte = hashlib.sha256(f"{jeton}|{service}|{chemin}".encode()).hexdigest()
    connu = cache.get(empreinte)
    if connu is not None:
        return connu

    for adresse in eureka.adresses(service)[:2]:
        try:
            reponse = requests.get(
                adresse + chemin,
                headers={"Authorization": f"Bearer {jeton}", "Accept": "application/json"},
                timeout=(2, 10),
            )
        except requests.RequestException:
            journal.warning("%s ne répond pas sur %s", service, adresse)
            continue
        if reponse.status_code != 200:
            raise ErreurService(service, reponse.status_code)
        donnees = reponse.json()
        cache.set(empreinte, donnees, settings.DUREE_CACHE)
        return donnees
    raise ErreurService(service)


def _lire_alertes(jeton):
    """La liste complète est réservée à l'admin : un user reçoit les alertes actives."""
    try:
        return lire("alerte-service", "/api/alertes", jeton), None
    except ErreurService as erreur:
        if erreur.statut not in (401, 403):
            raise
        return (
            lire("alerte-service", "/api/alertes/actives", jeton),
            "Alertes : seules les alertes actives sont comptées, l'historique est réservé à l'admin.",
        )


def collecter(jeton, besoins, station_id=None):
    """Lit en parallèle les données demandées.

    Si un service est arrêté, les autres statistiques restent disponibles
    et un avertissement explique ce qui manque.
    """
    chemin_releves = f"/releves/station/{station_id}" if station_id else "/releves"
    lectures = {
        "villes": lambda: (lire("ville-service", "/api/villes", jeton), None),
        "stations": lambda: (lire("station-service", "/api/stations", jeton), None),
        "releves": lambda: (lire("releve-service", chemin_releves, jeton), None),
        "previsions": lambda: (lire("prevision-service", "/api/previsions", jeton), None),
        "alertes": lambda: _lire_alertes(jeton),
    }

    resultat = Donnees()
    with ThreadPoolExecutor(max_workers=5) as executeur:
        taches = {nom: executeur.submit(lectures[nom]) for nom in besoins}
        for nom, tache in taches.items():
            try:
                valeurs, avertissement = tache.result()
                setattr(resultat, nom, valeurs)
                resultat.lectures_reussies += 1
                if avertissement:
                    resultat.avertissements.append(avertissement)
            except ErreurService as erreur:
                resultat.avertissements.append(erreur.message)
    return resultat
