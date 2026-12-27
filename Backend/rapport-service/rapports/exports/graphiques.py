"""Graphiques PNG avec Matplotlib, pour l'API et le rapport PDF.

On utilise Figure directement (et pas pyplot) : pyplot garde un état commun
et n'est pas fait pour plusieurs requêtes en même temps.
"""

from datetime import date
from io import BytesIO

from matplotlib.backends.backend_agg import FigureCanvasAgg
from matplotlib.dates import AutoDateLocator, DateFormatter
from matplotlib.figure import Figure
from matplotlib.ticker import MaxNLocator

BLEU, BLEU_CLAIR, ENCRE, GRIS = "#0a5fe0", "#a9cdf8", "#10163d", "#56648a"
COULEURS_NIVEAUX = {"VERT": "#3fa66b", "JAUNE": "#f2c230", "ORANGE": "#ee8433", "ROUGE": "#d13a4a"}
TYPES = {
    "CANICULE": "Canicule",
    "FROID": "Froid",
    "TEMPETE": "Tempête",
    "PLUIE_FORTE": "Pluie forte",
    "INONDATION": "Inondation",
}
MAX_BARRES = 12


def _figure(hauteur=3.4):
    figure = Figure(figsize=(8, hauteur), layout="constrained")
    FigureCanvasAgg(figure)
    axes = figure.add_subplot()
    axes.spines[["top", "right", "left"]].set_visible(False)
    axes.spines["bottom"].set_color("#c5d3e8")
    axes.tick_params(colors=GRIS, length=0, labelsize=9)
    axes.set_axisbelow(True)
    return figure, axes


def _legende(axes, colonnes):
    axes.legend(
        loc="lower left", bbox_to_anchor=(0, 1.01), ncols=colonnes,
        frameon=False, fontsize=9, labelcolor=ENCRE, borderaxespad=0,
    )


def _dates(axes, jours):
    localisateur = AutoDateLocator(minticks=1, maxticks=min(8, max(2, len(set(jours)))), interval_multiples=False)
    axes.xaxis.set_major_locator(localisateur)
    axes.xaxis.set_major_formatter(DateFormatter("%d/%m"))
    if len(set(jours)) == 1:
        axes.set_xticks([jours[0]])


def temperatures(contenu):
    lignes = contenu["temperatures"]["parJour"]
    if not lignes:
        return None
    figure, axes = _figure()
    jours = [date.fromisoformat(ligne["jour"]) for ligne in lignes]
    minimum, maximum, moyenne = (
        [ligne[cle] for ligne in lignes] for cle in ("minimum", "maximum", "moyenne")
    )
    if len(jours) > 1:
        axes.fill_between(jours, minimum, maximum, color=BLEU_CLAIR, alpha=0.55, lw=0, label="Du minimum au maximum")
    else:
        axes.vlines(jours, minimum, maximum, color=BLEU_CLAIR, lw=12, label="Du minimum au maximum")
    axes.plot(jours, moyenne, color=BLEU, lw=2, marker="o", ms=5, mec="white", label="Moyenne")
    axes.set_ylabel("°C", color=GRIS)
    axes.grid(axis="y", color="#e6edf7")
    _dates(axes, jours)
    _legende(axes, 2)
    return figure


def precision(contenu):
    lignes = contenu["precision"]["detail"][-MAX_BARRES:]
    if not lignes:
        return None
    figure, axes = _figure(1.2 + 0.32 * len(lignes))
    positions = range(len(lignes))
    axes.hlines(
        positions, [ligne["prevuMin"] for ligne in lignes], [ligne["prevuMax"] for ligne in lignes],
        color=BLEU_CLAIR, lw=9, capstyle="round", label="Intervalle prévu",
    )
    axes.plot(
        [ligne["mesure"] for ligne in lignes], positions, "o",
        color=ENCRE, mec="white", mew=1.5, ms=9, label="Mesuré (moyenne du jour)",
    )
    axes.set_yticks(
        positions,
        [f"{ligne['ville']}, {date.fromisoformat(ligne['jour']):%d/%m}" for ligne in lignes],
        color=ENCRE,
    )
    axes.set_ylim(len(lignes) - 0.4, -0.6)
    axes.set_xlabel("°C", color=GRIS)
    axes.grid(axis="x", color="#e6edf7")
    _legende(axes, 2)
    return figure


def alertes(contenu):
    lignes = contenu["alertes"]["parType"]
    if not lignes:
        return None
    figure, axes = _figure(1.2 + 0.42 * len(lignes))
    positions = list(range(len(lignes)))
    gauche = [0] * len(lignes)
    for niveau, couleur in COULEURS_NIVEAUX.items():
        valeurs = [ligne["parNiveau"][niveau] for ligne in lignes]
        if any(valeurs):
            axes.barh(positions, valeurs, left=gauche, height=0.56, color=couleur,
                      edgecolor="white", linewidth=1.5, label=niveau.capitalize())
            gauche = [debut + valeur for debut, valeur in zip(gauche, valeurs)]
    for position, total in zip(positions, gauche):
        axes.annotate(str(total), (total, position), xytext=(5, 0), textcoords="offset points",
                      va="center", color=ENCRE, fontsize=9, fontweight="bold")
    axes.set_yticks(positions, [TYPES[ligne["type"]] for ligne in lignes], color=ENCRE)
    axes.set_ylim(len(lignes) - 0.4, -0.6)
    axes.xaxis.set_major_locator(MaxNLocator(integer=True))
    axes.set_xlim(0, max(gauche) * 1.08)
    axes.set_xlabel("Nombre d'alertes", color=GRIS)
    _legende(axes, 4)
    return figure


def stations(contenu):
    lignes = sorted(
        contenu["stations"]["detail"], key=lambda ligne: -ligne["nombreReleves"]
    )[:MAX_BARRES]
    if not any(ligne["nombreReleves"] for ligne in lignes):
        return None
    figure, axes = _figure(1 + 0.36 * len(lignes))
    positions = list(range(len(lignes)))
    valeurs = [ligne["nombreReleves"] for ligne in lignes]
    axes.barh(positions, valeurs, height=0.56, color=BLEU)
    for position, valeur in zip(positions, valeurs):
        axes.annotate(str(valeur), (valeur, position), xytext=(5, 0), textcoords="offset points",
                      va="center", color=ENCRE, fontsize=9, fontweight="bold")
    axes.set_yticks(positions, [ligne["station"] for ligne in lignes], color=ENCRE)
    axes.set_ylim(len(lignes) - 0.4, -0.6)
    axes.xaxis.set_major_locator(MaxNLocator(integer=True))
    axes.set_xlim(0, max(valeurs) * 1.08)
    axes.set_xlabel("Nombre de relevés", color=GRIS)
    return figure


GRAPHIQUES = {
    "temperatures": temperatures,
    "precision": precision,
    "alertes": alertes,
    "stations": stations,
}


def dessiner(nom, contenu):
    """Renvoie l'image PNG et sa taille en pouces, ou None s'il n'y a rien à montrer."""
    figure = GRAPHIQUES[nom](contenu)
    if figure is None:
        return None
    image = BytesIO()
    figure.savefig(image, format="png", dpi=160, facecolor="white")
    image.seek(0)
    return image, tuple(figure.get_size_inches())
