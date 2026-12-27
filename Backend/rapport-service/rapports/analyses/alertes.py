"""Statistiques des alertes par type, niveau, ville et mois."""

import pandas as pd

from .tables import arrondi

TYPES = ["CANICULE", "FROID", "TEMPETE", "PLUIE_FORTE", "INONDATION"]
NIVEAUX = ["VERT", "JAUNE", "ORANGE", "ROUGE"]


def _par_niveau(groupe):
    return {niveau: int((groupe["niveau"] == niveau).sum()) for niveau in NIVEAUX}


def analyser(tables):
    alertes = tables.alertes.copy()
    alertes["mois"] = alertes["jour"].map(lambda jour: jour.strftime("%Y-%m"))

    terminees = alertes.dropna(subset=["dateDebut", "dateFin"])
    durees = pd.to_datetime(terminees["dateFin"], format="ISO8601", errors="coerce") - pd.to_datetime(
        terminees["dateDebut"], format="ISO8601", errors="coerce"
    )

    return {
        "global": {
            "total": len(alertes),
            "actives": int((alertes["statut"] == "ACTIVE").sum()),
            "terminees": int((alertes["statut"] == "TERMINEE").sum()),
            "rouges": int((alertes["niveau"] == "ROUGE").sum()),
            "dureeMoyenneHeures": arrondi(durees.dt.total_seconds().mean() / 3600) if len(durees) else None,
        },
        "parType": [
            {"type": type_, "total": len(groupe), "parNiveau": _par_niveau(groupe)}
            for type_ in TYPES
            if len(groupe := alertes[alertes["type"] == type_])
        ],
        "parNiveau": _par_niveau(alertes),
        "parVille": sorted(
            (
                {
                    "villeId": ville_id,
                    "ville": tables.nom_ville(ville_id),
                    "total": len(groupe),
                    "parNiveau": _par_niveau(groupe),
                }
                for ville_id, groupe in alertes.groupby("villeId")
            ),
            key=lambda ligne: (-ligne["total"], ligne["ville"]),
        ),
        "parMois": [
            {"mois": mois, "total": len(groupe)} for mois, groupe in alertes.groupby("mois", sort=True)
        ],
    }
