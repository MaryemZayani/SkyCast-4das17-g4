"""Annonce la création d'un rapport.

On publie sur notre propre exchange. On n'écoute pas les files des autres services :
chacune a un seul consommateur prévu, et lire un message le lui enlèverait.
"""

import json
import logging

import pika
from django.conf import settings
from pika.exceptions import AMQPError

journal = logging.getLogger("rapports")
EXCHANGE = "rapport_exchange"


def annoncer_rapport(rapport):
    message = {
        "rapportId": rapport.id,
        "titre": rapport.titre,
        "villeId": rapport.ville_id or None,
        "creePar": rapport.cree_par,
    }
    try:
        connexion = pika.BlockingConnection(
            pika.ConnectionParameters(
                host=settings.RABBITMQ_HOST,
                credentials=pika.PlainCredentials(
                    settings.RABBITMQ_USER, settings.RABBITMQ_PASSWORD
                ),
                socket_timeout=3,
                blocked_connection_timeout=3,
                connection_attempts=1,
            )
        )
        with connexion:
            canal = connexion.channel()
            canal.exchange_declare(EXCHANGE, exchange_type="fanout", durable=True)
            canal.basic_publish(
                exchange=EXCHANGE,
                routing_key="",
                body=json.dumps(message, ensure_ascii=False).encode(),
                properties=pika.BasicProperties(content_type="application/json"),
            )
        journal.info("[PRODUCER] rapport %s annoncé", rapport.id)
    except (AMQPError, OSError):
        # Le rapport est déjà enregistré : RabbitMQ arrêté ne doit pas bloquer l'utilisateur
        journal.warning("RabbitMQ ne répond pas : rapport %s non annoncé", rapport.id)
