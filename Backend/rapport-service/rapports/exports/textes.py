"""Mise en forme française, commune au PDF et à Excel."""

from datetime import date

ETATS = {"ACTIVE": "Active", "INACTIVE": "Inactive", "MAINTENANCE": "En maintenance"}


def jour(valeur):
    """2026-12-27 ou 2026-12-27T10:00:00 devient 27/12/2026."""
    return f"{date.fromisoformat(str(valeur)[:10]):%d/%m/%Y}" if valeur else "–"


def nombre(valeur, unite=""):
    if valeur is None:
        return "–"
    texte = f"{valeur:g}".replace(".", ",").replace("-", "−")
    return f"{texte} {unite}".strip()


def periode(contenu):
    filtres = contenu["filtres"]
    return f"Du {jour(filtres['debut'])} au {jour(filtres['fin'])}"
