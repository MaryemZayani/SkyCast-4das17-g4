"""Inscription dans Eureka et recherche des autres services, par l'API REST d'Eureka."""

import atexit
import logging
import random
import socket
import threading

import requests
from django.conf import settings

journal = logging.getLogger("rapports")
BATTEMENT = 30  # secondes entre deux signaux, comme les services Spring


def _instance_id():
    return f"{settings.EUREKA_HOTE}:{settings.NOM_SERVICE}:{settings.PORT}"


def _description():
    try:
        ip = socket.gethostbyname(socket.gethostname())
    except OSError:
        ip = "127.0.0.1"
    base = f"http://{settings.EUREKA_HOTE}:{settings.PORT}"
    return {
        "instance": {
            "instanceId": _instance_id(),
            "app": settings.NOM_SERVICE.upper(),
            "hostName": settings.EUREKA_HOTE,
            "ipAddr": ip,
            "status": "UP",
            "port": {"$": settings.PORT, "@enabled": "true"},
            "securePort": {"$": 443, "@enabled": "false"},
            "vipAddress": settings.NOM_SERVICE,
            "secureVipAddress": settings.NOM_SERVICE,
            "homePageUrl": f"{base}/",
            "statusPageUrl": f"{base}/actuator/health",
            "healthCheckUrl": f"{base}/actuator/health",
            "dataCenterInfo": {
                "@class": "com.netflix.appinfo.InstanceInfo$DefaultDataCenterInfo",
                "name": "MyOwn",
            },
            "leaseInfo": {"renewalIntervalInSecs": BATTEMENT, "durationInSecs": 90},
        }
    }


def _url_application():
    return f"{settings.EUREKA_URL}/apps/{settings.NOM_SERVICE.upper()}"


def inscrire():
    reponse = requests.post(_url_application(), json=_description(), timeout=5)
    reponse.raise_for_status()
    journal.info("Inscrit dans Eureka : %s", _instance_id())


def signaler():
    """Envoie le signal de vie. Eureka répond 404 s'il a redémarré : on se réinscrit."""
    reponse = requests.put(f"{_url_application()}/{_instance_id()}", timeout=5)
    if reponse.status_code == 404:
        inscrire()
    else:
        reponse.raise_for_status()


def desinscrire():
    try:
        requests.delete(f"{_url_application()}/{_instance_id()}", timeout=2)
    except requests.RequestException:
        pass


def demarrer_inscription():
    """Tourne en arrière-plan : le service démarre même si Eureka est éteint."""

    def boucle():
        inscrit = False
        arret = threading.Event()
        while True:
            try:
                signaler() if inscrit else inscrire()
                inscrit = True
                attente = BATTEMENT
            except requests.RequestException:
                journal.warning("Eureka ne répond pas, nouvel essai dans 10 secondes")
                attente = 10
            arret.wait(attente)

    threading.Thread(target=boucle, name="eureka", daemon=True).start()
    atexit.register(desinscrire)


def adresses(service):
    """Adresses des instances UP, mélangées pour répartir la charge.

    Si Eureka est éteint, on utilise l'adresse de secours des réglages.
    """
    try:
        reponse = requests.get(
            f"{settings.EUREKA_URL}/apps/{service.upper()}",
            headers={"Accept": "application/json"},
            timeout=2,
        )
        if reponse.status_code == 404:
            return []
        reponse.raise_for_status()
        instances = reponse.json()["application"]["instance"]
    except (requests.RequestException, KeyError, ValueError):
        return [settings.ADRESSES_DE_SECOURS[service]]

    if isinstance(instances, dict):
        instances = [instances]
    urls = [
        f"http://{instance['hostName']}:{instance['port']['$']}"
        for instance in instances
        if instance.get("status") == "UP"
    ]
    random.shuffle(urls)
    return urls
