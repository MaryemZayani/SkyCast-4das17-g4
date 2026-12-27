"""Précision des prévisions, comparées aux relevés réels du même jour et de la même ville.

L'écart suit la règle de prevision-service : distance entre la température mesurée
et le milieu de l'intervalle prévu. La mesure est ici la moyenne de tous les relevés du jour.
"""

import numpy as np

from .tables import arrondi


def _indicateurs(lignes):
    if lignes.empty:
        return {
            "nombreComparaisons": 0,
            "ecartMoyen": None,
            "ecartQuadratique": None,
            "biais": None,
            "tauxDansIntervalle": None,
        }
    difference = lignes["mesure"] - lignes["milieu"]
    return {
        "nombreComparaisons": len(lignes),
        "ecartMoyen": arrondi(difference.abs().mean()),
        "ecartQuadratique": arrondi(np.sqrt((difference**2).mean())),
        # Positif : il a fait plus chaud que prévu
        "biais": arrondi(difference.mean()),
        "tauxDansIntervalle": arrondi(lignes["dansIntervalle"].mean() * 100),
    }


def analyser(tables):
    mesures = (
        tables.releves.dropna(subset=["temperature"])
        .query("villeId != ''")
        .groupby(["villeId", "jour"])["temperature"]
        .agg(mesure="mean", nombreMesures="count")
        .reset_index()
    )
    # Si une ville a deux prévisions pour le même jour, on garde la plus récente
    previsions = (
        tables.previsions.dropna(subset=["temperatureMin", "temperatureMax"])
        .sort_values("id")
        .drop_duplicates(["villeId", "jour"], keep="last")
    )

    lignes = previsions.merge(mesures, on=["villeId", "jour"], how="inner")
    lignes["milieu"] = (lignes["temperatureMin"] + lignes["temperatureMax"]).astype(float) / 2
    lignes["ecart"] = (lignes["mesure"].astype(float) - lignes["milieu"]).abs()
    lignes["dansIntervalle"] = (lignes["mesure"] >= lignes["temperatureMin"]) & (
        lignes["mesure"] <= lignes["temperatureMax"]
    )
    lignes = lignes.sort_values(["jour", "villeId"])

    return {
        "global": {
            "nombrePrevisions": len(previsions),
            **_indicateurs(lignes),
        },
        "parVille": sorted(
            (
                {"villeId": ville_id, "ville": tables.nom_ville(ville_id), **_indicateurs(groupe)}
                for ville_id, groupe in lignes.groupby("villeId")
            ),
            key=lambda ligne: ligne["ville"],
        ),
        "detail": [
            {
                "jour": ligne["jour"].isoformat(),
                "ville": tables.nom_ville(ligne["villeId"]),
                "prevuMin": arrondi(ligne["temperatureMin"]),
                "prevuMax": arrondi(ligne["temperatureMax"]),
                "mesure": arrondi(ligne["mesure"]),
                "nombreMesures": int(ligne["nombreMesures"]),
                "ecart": arrondi(ligne["ecart"]),
                "dansIntervalle": bool(ligne["dansIntervalle"]),
            }
            for ligne in lignes.to_dict("records")
        ],
    }
