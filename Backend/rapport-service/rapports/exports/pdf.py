"""Rapport PDF avec ReportLab."""

from io import BytesIO
from xml.sax.saxutils import escape

from reportlab.lib import colors
from reportlab.lib.enums import TA_RIGHT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.units import cm
from reportlab.platypus import Image, KeepTogether, Paragraph, SimpleDocTemplate, Spacer, Table, TableStyle

from .graphiques import TYPES, dessiner
from .textes import ETATS, jour, nombre, periode

BLEU, ENCRE, GRIS = colors.HexColor("#0a5fe0"), colors.HexColor("#10163d"), colors.HexColor("#56648a")
FOND, TRAIT = colors.HexColor("#eaf2ff"), colors.HexColor("#d3e0f3")

TITRE = ParagraphStyle("titre", fontName="Helvetica-Bold", fontSize=22, leading=27, textColor=ENCRE)
SOUS_TITRE = ParagraphStyle("sous_titre", fontName="Helvetica", fontSize=11, leading=16, textColor=GRIS)
SECTION = ParagraphStyle("section", fontName="Helvetica-Bold", fontSize=15, leading=19, textColor=BLEU,
                         spaceBefore=16, spaceAfter=6)
TEXTE = ParagraphStyle("texte", fontName="Helvetica", fontSize=10.5, leading=15, textColor=ENCRE, spaceAfter=6)
CELLULE = ParagraphStyle("cellule", parent=TEXTE, fontSize=9, leading=11.5, spaceAfter=0)
CELLULE_DROITE = ParagraphStyle("cellule_droite", parent=CELLULE, alignment=TA_RIGHT)
ENTETE = ParagraphStyle("entete", parent=CELLULE, fontName="Helvetica-Bold")
ENTETE_DROITE = ParagraphStyle("entete_droite", parent=ENTETE, alignment=TA_RIGHT)
CHIFFRE = ParagraphStyle("chiffre", fontName="Helvetica-Bold", fontSize=17, leading=21, textColor=ENCRE)
LEGENDE = ParagraphStyle("legende", fontName="Helvetica", fontSize=8.5, leading=11, textColor=GRIS)

LARGEUR = A4[0] - 3.6 * cm


def _tableau(entetes, lignes, largeurs, colonnes_texte):
    """Texte à gauche, nombres à droite. L'en-tête est répété sur chaque page."""

    def cellule(valeur, colonne, gras=False):
        gauche = colonne < colonnes_texte
        style = (ENTETE if gauche else ENTETE_DROITE) if gras else (CELLULE if gauche else CELLULE_DROITE)
        return Paragraph(escape(str(valeur)), style)

    contenu = [[cellule(v, i, gras=True) for i, v in enumerate(entetes)]]
    contenu += [[cellule(v, i) for i, v in enumerate(ligne)] for ligne in lignes]
    tableau = Table(contenu, colWidths=[LARGEUR * part for part in largeurs], repeatRows=1)
    tableau.setStyle(
        TableStyle(
            [
                ("BACKGROUND", (0, 0), (-1, 0), FOND),
                ("LINEBELOW", (0, 0), (-1, -1), 0.5, TRAIT),
                ("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
                ("TOPPADDING", (0, 0), (-1, -1), 5),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 5),
            ]
        )
    )
    return tableau


def _chiffres(valeurs):
    """Une rangée de chiffres clés : (valeur, légende)."""
    cellules = [[Paragraph(escape(v), CHIFFRE), Paragraph(escape(legende), LEGENDE)] for v, legende in valeurs]
    tableau = Table([cellules], colWidths=[LARGEUR / len(valeurs)] * len(valeurs))
    tableau.setStyle(
        TableStyle(
            [
                ("BACKGROUND", (0, 0), (-1, -1), FOND),
                ("VALIGN", (0, 0), (-1, -1), "TOP"),
                ("LEFTPADDING", (0, 0), (-1, -1), 10),
                ("TOPPADDING", (0, 0), (-1, -1), 9),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 9),
            ]
        )
    )
    return tableau


def _graphique(nom, contenu):
    resultat = dessiner(nom, contenu)
    if resultat is None:
        return []
    image, (largeur, hauteur) = resultat
    return [Spacer(1, 8), Image(image, width=LARGEUR, height=LARGEUR * hauteur / largeur), Spacer(1, 8)]


def _temperatures(contenu):
    donnees = contenu["temperatures"]
    resume = donnees["global"]
    if not resume["nombreMesures"]:
        return [Paragraph("Températures", SECTION), Paragraph("Aucun relevé pour ces filtres.", TEXTE)]
    return [
        KeepTogether(
            [
                Paragraph("Températures", SECTION),
                _chiffres(
                    [
                        (nombre(resume["minimum"], "°C"), "Minimum"),
                        (nombre(resume["moyenne"], "°C"), "Moyenne"),
                        (nombre(resume["maximum"], "°C"), "Maximum"),
                        (nombre(resume["nombreMesures"]), "Mesures"),
                    ]
                ),
                *_graphique("temperatures", contenu),
            ]
        ),
        _tableau(
            ["Station", "Ville", "Mesures", "Min (°C)", "Moy. (°C)", "Max (°C)"],
            [
                [l["station"], l["ville"], l["nombreMesures"], nombre(l["minimum"]), nombre(l["moyenne"]), nombre(l["maximum"])]
                for l in donnees["parStation"]
            ],
            [0.26, 0.22, 0.13, 0.13, 0.13, 0.13],
            colonnes_texte=2,
        ),
    ]


def _precision(contenu):
    donnees = contenu["precision"]
    resume = donnees["global"]
    if not resume["nombreComparaisons"]:
        texte = "Aucune prévision n'a de relevé le même jour dans la même ville : la comparaison est impossible."
        return [Paragraph("Précision des prévisions", SECTION), Paragraph(texte, TEXTE)]
    return [
        KeepTogether(
            [
                Paragraph("Précision des prévisions", SECTION),
                _chiffres(
                    [
                        (nombre(resume["ecartMoyen"], "°C"), "Écart moyen"),
                        (nombre(resume["tauxDansIntervalle"], "%"), "Mesures dans l'intervalle prévu"),
                        (nombre(resume["biais"], "°C"), "Biais (positif : plus chaud que prévu)"),
                        (nombre(resume["nombreComparaisons"]), "Jours comparés"),
                    ]
                ),
                *_graphique("precision", contenu),
            ]
        ),
        Paragraph(
            "L'écart est la distance entre la moyenne des relevés du jour et le milieu de l'intervalle prévu.", TEXTE
        ),
        _tableau(
            ["Date", "Ville", "Prévu (°C)", "Mesuré (°C)", "Relevés", "Écart (°C)"],
            [
                [jour(l["jour"]), l["ville"], f"{nombre(l['prevuMin'])} à {nombre(l['prevuMax'])}",
                 nombre(l["mesure"]), l["nombreMesures"], nombre(l["ecart"])]
                for l in donnees["detail"]
            ],
            [0.16, 0.24, 0.17, 0.16, 0.12, 0.15],
            colonnes_texte=2,
        ),
    ]


def _alertes(contenu):
    donnees = contenu["alertes"]
    resume = donnees["global"]
    if not resume["total"]:
        return [Paragraph("Alertes", SECTION), Paragraph("Aucune alerte pour ces filtres.", TEXTE)]
    return [
        KeepTogether(
            [
                Paragraph("Alertes", SECTION),
                _chiffres(
                    [
                        (nombre(resume["total"]), "Alertes"),
                        (nombre(resume["actives"]), "Encore actives"),
                        (nombre(resume["rouges"]), "Niveau rouge"),
                        (nombre(resume["dureeMoyenneHeures"], "h"), "Durée moyenne"),
                    ]
                ),
                *_graphique("alertes", contenu),
            ]
        ),
        _tableau(
            ["Ville", "Total", "Vert", "Jaune", "Orange", "Rouge"],
            [[l["ville"], l["total"], *l["parNiveau"].values()] for l in donnees["parVille"]],
            [0.35, 0.13, 0.13, 0.13, 0.13, 0.13],
            colonnes_texte=1,
        ),
    ]


def _stations(contenu):
    donnees = contenu["stations"]
    resume = donnees["global"]
    if not resume["total"]:
        return [Paragraph("Activité des stations", SECTION), Paragraph("Aucune station pour ces filtres.", TEXTE)]
    return [
        KeepTogether(
            [
                Paragraph("Activité des stations", SECTION),
                _chiffres(
                    [
                        (nombre(resume["total"]), "Stations"),
                        (nombre(resume["parEtat"]["ACTIVE"]), "Actives"),
                        (nombre(resume["silencieuses"]), "Actives sans aucun relevé"),
                        (nombre(resume["nombreReleves"]), "Relevés reçus"),
                    ]
                ),
                *_graphique("stations", contenu),
            ]
        ),
        _tableau(
            ["Station", "Ville", "État", "Relevés", "Jours actifs", "Dernier relevé"],
            [
                [l["station"], l["ville"], ETATS.get(l["etat"], l["etat"]), l["nombreReleves"],
                 f"{l['joursActifs']} ({nombre(l['tauxActivite'], '%')})", jour(l["dernierReleve"])]
                for l in donnees["detail"]
            ],
            [0.24, 0.18, 0.17, 0.11, 0.14, 0.16],
            colonnes_texte=3,
        ),
    ]


def generer(titre, contenu, auteur, cree_le):
    def pied_de_page(canevas, document):
        canevas.saveState()
        canevas.setFont("Helvetica", 8.5)
        canevas.setFillColor(GRIS)
        canevas.drawString(1.8 * cm, 1.1 * cm, f"SkyCast, créé le {cree_le:%d/%m/%Y à %H:%M} par {auteur}")
        canevas.drawRightString(A4[0] - 1.8 * cm, 1.1 * cm, f"Page {document.page}")
        canevas.restoreState()

    filtres = contenu["filtres"]
    elements = [
        Paragraph(escape(titre), TITRE),
        Paragraph(escape(f"{periode(contenu)}. {filtres['ville']}, {filtres['station'].lower() if filtres['stationId'] is None else filtres['station']}."), SOUS_TITRE),
    ]
    if contenu["avertissements"]:
        elements += [Spacer(1, 8), Paragraph("<b>Données incomplètes</b>", TEXTE)]
        elements += [Paragraph(escape(texte), TEXTE) for texte in contenu["avertissements"]]
    elements += _temperatures(contenu) + _precision(contenu) + _alertes(contenu) + _stations(contenu)

    fichier = BytesIO()
    SimpleDocTemplate(
        fichier, pagesize=A4, title=titre, author="SkyCast",
        leftMargin=1.8 * cm, rightMargin=1.8 * cm, topMargin=1.8 * cm, bottomMargin=2 * cm,
    ).build(elements, onFirstPage=pied_de_page, onLaterPages=pied_de_page)
    return fichier.getvalue()
