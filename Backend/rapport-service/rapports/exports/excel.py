"""Rapport Excel avec OpenPyXL : un onglet par analyse, avec de vrais nombres et de vraies dates."""

from datetime import date
from io import BytesIO

from openpyxl import Workbook
from openpyxl.chart import BarChart, LineChart, Reference
from openpyxl.styles import Alignment, Font, PatternFill
from openpyxl.utils import get_column_letter
from openpyxl.worksheet.properties import PageSetupProperties

from .graphiques import TYPES
from .textes import ETATS, periode

ENTETE = PatternFill("solid", fgColor="0A5FE0")


def _date(valeur):
    return date.fromisoformat(str(valeur)[:10]) if valeur else None


def _ecrire(feuille, ligne, colonne, valeur):
    cellule = feuille.cell(ligne, colonne, valeur)
    if isinstance(valeur, str):
        # Un nom qui commence par "=" doit rester du texte, pas devenir une formule
        cellule.data_type = "s"
    elif isinstance(valeur, date):
        cellule.number_format = "DD/MM/YYYY"
    elif isinstance(valeur, float):
        cellule.number_format = "0.0"
    return cellule


def _onglet(classeur, nom, entetes, lignes):
    feuille = classeur.create_sheet(nom)
    for colonne, entete in enumerate(entetes, 1):
        cellule = _ecrire(feuille, 1, colonne, entete)
        cellule.font = Font(name="Calibri", bold=True, color="FFFFFF")
        cellule.fill = ENTETE
        nombres = any(isinstance(ligne[colonne - 1], (int, float, date)) for ligne in lignes)
        cellule.alignment = Alignment(
            horizontal="right" if nombres else "left", vertical="center", wrap_text=True
        )
    for numero, valeurs in enumerate(lignes, 2):
        for colonne, valeur in enumerate(valeurs, 1):
            _ecrire(feuille, numero, colonne, valeur)

    feuille.row_dimensions[1].height = 32
    feuille.freeze_panes = "A2"
    feuille.page_setup.orientation = "landscape"
    feuille.page_setup.fitToHeight = 0
    feuille.sheet_properties.pageSetUpPr = PageSetupProperties(fitToPage=True)
    if lignes:
        feuille.auto_filter.ref = feuille.dimensions
    for colonne, entete in enumerate(entetes, 1):
        plus_long = max([len(str(ligne[colonne - 1] or "")) for ligne in lignes] + [len(entete) * 0.8])
        feuille.column_dimensions[get_column_letter(colonne)].width = min(40, max(12, plus_long + 3))
    return feuille


def _resume(classeur, titre, contenu, auteur, cree_le):
    feuille = classeur.active
    feuille.title = "Résumé"
    feuille.sheet_view.showGridLines = False
    feuille.column_dimensions["A"].width = 44
    feuille.column_dimensions["B"].width = 30

    _ecrire(feuille, 1, 1, titre).font = Font(name="Calibri", bold=True, size=18, color="10163D")
    filtres = contenu["filtres"]
    temperatures, precision = contenu["temperatures"]["global"], contenu["precision"]["global"]
    alertes, stations = contenu["alertes"]["global"], contenu["stations"]["global"]

    lignes = [
        ("Période", periode(contenu)),
        ("Ville", filtres["ville"]),
        ("Station", filtres["station"]),
        ("Créé par", f"{auteur}, le {cree_le:%d/%m/%Y à %H:%M}"),
        None,
        ("Température minimale (°C)", temperatures["minimum"]),
        ("Température moyenne (°C)", temperatures["moyenne"]),
        ("Température maximale (°C)", temperatures["maximum"]),
        ("Nombre de mesures", temperatures["nombreMesures"]),
        None,
        ("Écart moyen des prévisions (°C)", precision["ecartMoyen"]),
        ("Mesures dans l'intervalle prévu (%)", precision["tauxDansIntervalle"]),
        ("Jours comparés", precision["nombreComparaisons"]),
        None,
        ("Alertes", alertes["total"]),
        ("Alertes encore actives", alertes["actives"]),
        ("Alertes rouges", alertes["rouges"]),
        None,
        ("Stations", stations["total"]),
        ("Stations actives sans aucun relevé", stations["silencieuses"]),
    ]
    for numero, ligne in enumerate(lignes, 3):
        if ligne:
            _ecrire(feuille, numero, 1, ligne[0]).font = Font(name="Calibri", color="56648A")
            valeur = _ecrire(feuille, numero, 2, "Pas de donnée" if ligne[1] is None else ligne[1])
            valeur.font = Font(name="Calibri", bold=True)
            valeur.alignment = Alignment(horizontal="left")

    for numero, texte in enumerate(contenu["avertissements"], len(lignes) + 4):
        _ecrire(feuille, numero, 1, f"Données incomplètes. {texte}").font = Font(name="Calibri", color="B3261E")


def generer(titre, contenu, auteur, cree_le):
    classeur = Workbook()
    _resume(classeur, titre, contenu, auteur, cree_le)

    par_jour = contenu["temperatures"]["parJour"]
    feuille = _onglet(
        classeur, "Températures",
        ["Date", "Minimum (°C)", "Moyenne (°C)", "Maximum (°C)", "Mesures"],
        [[_date(l["jour"]), l["minimum"], l["moyenne"], l["maximum"], l["nombreMesures"]] for l in par_jour],
    )
    if len(par_jour) > 1:
        graphique = LineChart()
        graphique.title = "Températures par jour (°C)"
        graphique.height, graphique.width = 9, 18
        fin = len(par_jour) + 1
        graphique.add_data(Reference(feuille, min_col=2, max_col=4, min_row=1, max_row=fin), titles_from_data=True)
        graphique.set_categories(Reference(feuille, min_col=1, min_row=2, max_row=fin))
        for serie, couleur in zip(graphique.series, ("7FBCFF", "0A5FE0", "10163D")):
            serie.graphicalProperties.line.solidFill = couleur
            serie.smooth = False
        graphique.x_axis.number_format = "DD/MM"
        graphique.x_axis.delete = graphique.y_axis.delete = False
        feuille.add_chart(graphique, "G2")

    _onglet(
        classeur, "Températures par station",
        ["Station", "Ville", "Minimum (°C)", "Moyenne (°C)", "Maximum (°C)", "Mesures"],
        [
            [l["station"], l["ville"], l["minimum"], l["moyenne"], l["maximum"], l["nombreMesures"]]
            for l in contenu["temperatures"]["parStation"]
        ],
    )
    _onglet(
        classeur, "Précision",
        ["Date", "Ville", "Prévu min (°C)", "Prévu max (°C)", "Mesuré (°C)", "Relevés", "Écart (°C)", "Dans l'intervalle"],
        [
            [_date(l["jour"]), l["ville"], l["prevuMin"], l["prevuMax"], l["mesure"], l["nombreMesures"],
             l["ecart"], "Oui" if l["dansIntervalle"] else "Non"]
            for l in contenu["precision"]["detail"]
        ],
    )

    par_type = contenu["alertes"]["parType"]
    feuille = _onglet(
        classeur, "Alertes par type",
        ["Type", "Vert", "Jaune", "Orange", "Rouge", "Total"],
        [[TYPES[l["type"]], *l["parNiveau"].values(), l["total"]] for l in par_type],
    )
    if par_type:
        graphique = BarChart()
        graphique.type, graphique.grouping, graphique.overlap = "bar", "stacked", 100
        graphique.title = "Alertes par type et niveau"
        graphique.height, graphique.width = 8, 16
        fin = len(par_type) + 1
        graphique.add_data(Reference(feuille, min_col=2, max_col=5, min_row=1, max_row=fin), titles_from_data=True)
        graphique.set_categories(Reference(feuille, min_col=1, min_row=2, max_row=fin))
        for serie, couleur in zip(graphique.series, ("3FA66B", "F2C230", "EE8433", "D13A4A")):
            serie.graphicalProperties.solidFill = couleur
        graphique.x_axis.delete = graphique.y_axis.delete = False
        feuille.add_chart(graphique, "H2")

    _onglet(
        classeur, "Alertes par ville",
        ["Ville", "Vert", "Jaune", "Orange", "Rouge", "Total"],
        [[l["ville"], *l["parNiveau"].values(), l["total"]] for l in contenu["alertes"]["parVille"]],
    )
    _onglet(
        classeur, "Stations",
        ["Station", "Ville", "État", "Relevés", "Jours actifs", "Activité (%)", "Dernier relevé"],
        [
            [l["station"], l["ville"], ETATS.get(l["etat"], l["etat"]), l["nombreReleves"],
             l["joursActifs"], l["tauxActivite"], _date(l["dernierReleve"])]
            for l in contenu["stations"]["detail"]
        ],
    )

    fichier = BytesIO()
    classeur.save(fichier)
    return fichier.getvalue()
