"""Tests des calculs, avec des valeurs vérifiables à la main. Lancer : python manage.py test"""

from datetime import date
from unittest import TestCase

from rapports.analyses import tableau_de_bord
from rapports.analyses.tables import Filtres, preparer
from rapports.clients.services import Donnees

VILLES = [{"id": "t", "nom": "Tunis"}, {"id": "s", "nom": "Sfax"}]
STATIONS = [
    {"id": 1, "nom": "Carthage", "villeId": "t", "etat": "ACTIVE"},
    {"id": 2, "nom": "Port de Sfax", "villeId": "s", "etat": "ACTIVE"},
    {"id": 3, "nom": "Ariana", "villeId": "t", "etat": "MAINTENANCE"},
]
RELEVES = [
    {"id": 1, "dateReleve": "2026-12-25T08:00:00", "temperature": 10.0, "stationId": 1},
    {"id": 2, "dateReleve": "2026-12-25T14:00:00.123", "temperature": 20.0, "stationId": 1},
    {"id": 3, "dateReleve": "2026-12-26T10:00:00", "temperature": 15.0, "stationId": 1},
    {"id": 4, "dateReleve": "2026-12-26T11:00:00", "temperature": 999.0, "stationId": 1},
    {"id": 5, "dateReleve": "2026-11-01T10:00:00", "temperature": 30.0, "stationId": 1},
]
PREVISIONS = [
    {"id": 1, "datePrevision": "2026-12-25", "temperatureMin": 9.0, "temperatureMax": 17.0, "villeId": "t"},
    {"id": 2, "datePrevision": "2026-12-26", "temperatureMin": 4.0, "temperatureMax": 10.0, "villeId": "t"},
    {"id": 3, "datePrevision": "2026-12-26", "temperatureMin": 9.0, "temperatureMax": 11.0, "villeId": "t"},
    {"id": 4, "datePrevision": "2026-12-26", "temperatureMin": 9.0, "temperatureMax": 17.0, "villeId": "s"},
]
ALERTES = [
    {"id": "a", "type": "FROID", "niveau": "JAUNE", "statut": "TERMINEE", "villeId": "t", "stationId": 1,
     "dateDebut": "2026-12-25T00:00:00", "dateFin": "2026-12-25T06:00:00"},
    {"id": "b", "type": "FROID", "niveau": "ROUGE", "statut": "ACTIVE", "villeId": "s", "stationId": None,
     "dateDebut": "2026-12-26T00:00:00", "dateFin": None},
]


def analyser(ville_id="", station_id=None, **donnees):
    contenu = {
        "villes": VILLES, "stations": STATIONS, "releves": RELEVES,
        "previsions": PREVISIONS, "alertes": ALERTES, **donnees,
    }
    filtres = Filtres(date(2026, 12, 24), date(2026, 12, 27), ville_id, station_id)
    return tableau_de_bord.construire(preparer(Donnees(**contenu), filtres))


class AnalysesTest(TestCase):
    def test_temperatures(self):
        resultat = analyser()
        self.assertEqual(
            resultat["temperatures"]["global"],
            {"nombreMesures": 3, "minimum": 10.0, "maximum": 20.0, "moyenne": 15.0},
        )
        self.assertEqual([jour["moyenne"] for jour in resultat["temperatures"]["parJour"]], [15.0, 15.0])

    def test_temperature_impossible_signalee(self):
        self.assertIn("1 température(s) impossible(s)", analyser()["avertissements"][0])

    def test_precision(self):
        # 25/12 : milieu 13, mesuré 15, écart 2. 26/12 : milieu 10 (prévision 3), mesuré 15, écart 5
        precision = analyser()["precision"]
        self.assertEqual([ligne["ecart"] for ligne in precision["detail"]], [2.0, 5.0])
        self.assertEqual(precision["global"]["ecartMoyen"], 3.5)
        self.assertEqual(precision["global"]["biais"], 3.5)
        self.assertEqual(precision["global"]["ecartQuadratique"], 3.8)
        self.assertEqual(precision["global"]["tauxDansIntervalle"], 50.0)
        self.assertEqual(precision["global"]["nombrePrevisions"], 3)

    def test_alertes(self):
        alertes = analyser()["alertes"]
        self.assertEqual(
            alertes["global"],
            {"total": 2, "actives": 1, "terminees": 1, "rouges": 1, "dureeMoyenneHeures": 6.0},
        )
        self.assertEqual(alertes["parType"][0]["parNiveau"], {"VERT": 0, "JAUNE": 1, "ORANGE": 0, "ROUGE": 1})

    def test_stations(self):
        # Le relevé impossible compte quand même : la station a bien envoyé quelque chose
        stations = analyser()["stations"]
        self.assertEqual(stations["global"]["silencieuses"], 1)
        carthage = next(ligne for ligne in stations["detail"] if ligne["station"] == "Carthage")
        self.assertEqual((carthage["nombreReleves"], carthage["joursActifs"], carthage["tauxActivite"]), (4, 2, 50.0))

    def test_filtre_ville(self):
        resultat = analyser(ville_id="s")
        self.assertEqual(resultat["temperatures"]["global"]["nombreMesures"], 0)
        self.assertIsNone(resultat["temperatures"]["global"]["moyenne"])
        self.assertEqual(resultat["alertes"]["global"]["total"], 1)

    def test_filtre_station(self):
        resultat = analyser(station_id=1)
        self.assertEqual(resultat["alertes"]["global"]["total"], 1)
        self.assertEqual(resultat["stations"]["global"]["total"], 1)

    def test_sans_aucune_donnee(self):
        resultat = analyser(villes=[], stations=[], releves=[], previsions=[], alertes=[])
        self.assertEqual(resultat["alertes"]["global"]["total"], 0)
        self.assertEqual(resultat["precision"]["global"]["nombreComparaisons"], 0)
