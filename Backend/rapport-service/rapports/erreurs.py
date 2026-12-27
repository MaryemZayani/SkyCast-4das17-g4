"""Les erreurs du service, au même format que les services Spring : {status, message}."""

import logging

from rest_framework.exceptions import APIException, ValidationError
from rest_framework.response import Response

journal = logging.getLogger("rapports")


class ServiceIndisponible(APIException):
    status_code = 503
    default_detail = "Un service nécessaire ne répond pas."


class RequeteInvalide(APIException):
    status_code = 400
    default_detail = "La demande n'est pas valide."


def _premier_message(detail):
    """Une erreur de validation peut contenir des listes ou des dictionnaires."""
    if isinstance(detail, dict):
        champ, valeur = next(iter(detail.items()))
        message = _premier_message(valeur)
        return message if champ in ("detail", "non_field_errors") else f"{champ} : {message}"
    if isinstance(detail, (list, tuple)):
        return _premier_message(detail[0])
    return str(detail)


def gerer_erreur(erreur, contexte):
    # Import ici, et pas en haut du fichier : rest_framework.views charge notre
    # authentification, qui charge ce fichier. En haut, les deux s'attendraient.
    from rest_framework.views import exception_handler

    reponse = exception_handler(erreur, contexte)
    if reponse is None:
        journal.exception("Erreur non prévue", exc_info=erreur)
        return Response({"status": 500, "message": "Erreur interne du service."}, status=500)

    detail = erreur.detail if isinstance(erreur, ValidationError) else reponse.data
    reponse.data = {"status": reponse.status_code, "message": _premier_message(detail)}
    return reponse