import re
import unicodedata

from django.http import HttpResponse
from django.shortcuts import get_object_or_404
from django.utils import timezone
from drf_spectacular.types import OpenApiTypes
from drf_spectacular.utils import OpenApiParameter, extend_schema
from rest_framework import status
from rest_framework.negotiation import DefaultContentNegotiation
from rest_framework.response import Response
from rest_framework.views import APIView

from .clients.rabbitmq import annoncer_rapport
from .exports import excel, graphiques, pdf
from .erreurs import RequeteInvalide
from .models import Rapport
from .serializers import (
    FiltresSerializer,
    RapportDemandeSerializer,
    RapportDetailSerializer,
    RapportSerializer,
)
from .statistiques import calculer


def lire_filtres(request):
    demande = FiltresSerializer(data=request.query_params)
    demande.is_valid(raise_exception=True)
    return demande.filtres()


class Sante(APIView):
    """État du service : public, utilisé par Eureka et Docker."""

    authentication_classes = []
    permission_classes = []

    @extend_schema(exclude=True)
    def get(self, request):
        return Response({"status": "UP"})


class FormatFixe(DefaultContentNegotiation):
    """Pour une image ou un fichier : le format est imposé, quel que soit l'en-tête Accept."""

    def select_renderer(self, request, renderers, format_suffix=None):
        return renderers[0], renderers[0].media_type


# ----- Statistiques -----


class TableauDeBord(APIView):
    @extend_schema(
        tags=["Statistiques"], summary="Toutes les statistiques en un seul appel",
        parameters=[FiltresSerializer], responses=OpenApiTypes.OBJECT,
    )
    def get(self, request):
        return Response(calculer(request.auth, lire_filtres(request)))


class Statistique(APIView):
    """Une seule analyse. Son nom est donné dans urls.py."""

    analyse = None

    @extend_schema(
        tags=["Statistiques"], summary="Une analyse : températures, précision, alertes ou stations",
        parameters=[FiltresSerializer], responses=OpenApiTypes.OBJECT,
    )
    def get(self, request):
        return Response(calculer(request.auth, lire_filtres(request), (self.analyse,)))


class Graphique(APIView):
    content_negotiation_class = FormatFixe

    @extend_schema(
        tags=["Statistiques"], summary="Un graphique en image PNG",
        parameters=[
            FiltresSerializer,
            OpenApiParameter("nom", str, OpenApiParameter.PATH, enum=list(graphiques.GRAPHIQUES)),
        ],
        responses={(200, "image/png"): OpenApiTypes.BINARY, 204: None},
    )
    def get(self, request, nom):
        if nom not in graphiques.GRAPHIQUES:
            choix = ", ".join(graphiques.GRAPHIQUES)
            raise RequeteInvalide(f"Graphique inconnu. Choix possibles : {choix}.")
        resultat = graphiques.dessiner(nom, calculer(request.auth, lire_filtres(request), (nom,)))
        if resultat is None:
            return Response(status=status.HTTP_204_NO_CONTENT)
        return HttpResponse(resultat[0].getvalue(), content_type="image/png")


# ----- Rapports -----


def rapports_visibles(utilisateur):
    """L'admin voit tous les rapports, un user voit les siens."""
    if utilisateur.est_admin:
        return Rapport.objects.all()
    return Rapport.objects.filter(auteur_id=utilisateur.id)


class RapportListe(APIView):
    @extend_schema(tags=["Rapports"], summary="Lister les rapports", responses=RapportSerializer(many=True))
    def get(self, request):
        rapports = rapports_visibles(request.user).defer("contenu")
        return Response(RapportSerializer(rapports, many=True).data)

    @extend_schema(
        tags=["Rapports"], summary="Créer un rapport",
        request=RapportDemandeSerializer, responses={201: RapportSerializer},
    )
    def post(self, request):
        demande = RapportDemandeSerializer(data=request.data)
        demande.is_valid(raise_exception=True)
        filtres = demande.filtres()
        contenu = calculer(request.auth, filtres)

        rapport = Rapport.objects.create(
            titre=demande.validated_data["titre"],
            ville_id=filtres.ville_id,
            ville=contenu["filtres"]["ville"],
            station_id=filtres.station_id,
            station=contenu["filtres"]["station"],
            date_debut=filtres.debut,
            date_fin=filtres.fin,
            contenu=contenu,
            auteur_id=request.user.id,
            cree_par=request.user.nom,
        )
        annoncer_rapport(rapport)
        return Response(RapportSerializer(rapport).data, status=status.HTTP_201_CREATED)


class RapportDetail(APIView):
    @extend_schema(tags=["Rapports"], summary="Consulter un rapport", responses=RapportDetailSerializer)
    def get(self, request, rapport_id):
        rapport = get_object_or_404(rapports_visibles(request.user), pk=rapport_id)
        return Response(RapportDetailSerializer(rapport).data)

    @extend_schema(tags=["Rapports"], summary="Supprimer un rapport", responses={204: None})
    def delete(self, request, rapport_id):
        get_object_or_404(rapports_visibles(request.user), pk=rapport_id).delete()
        return Response(status=status.HTTP_204_NO_CONTENT)


def nom_de_fichier(titre, extension):
    """« Météo de Tunis » devient « Meteo-de-Tunis.pdf »."""
    sans_accent = unicodedata.normalize("NFKD", titre).encode("ascii", "ignore").decode()
    propre = re.sub(r"[^A-Za-z0-9]+", "-", sans_accent).strip("-") or "rapport"
    return f"{propre}.{extension}"


class RapportFichier(APIView):
    """Télécharger un rapport. Les classes RapportPdf et RapportExcel donnent le format."""

    content_negotiation_class = FormatFixe
    module = None
    extension = ""
    type_contenu = ""

    @extend_schema(
        tags=["Rapports"], summary="Télécharger un rapport en PDF ou en Excel",
        responses={(200, "application/octet-stream"): OpenApiTypes.BINARY},
    )
    def get(self, request, rapport_id):
        rapport = get_object_or_404(rapports_visibles(request.user), pk=rapport_id)
        fichier = self.module.generer(
            rapport.titre, rapport.contenu, rapport.cree_par, timezone.localtime(rapport.cree_le)
        )
        nom = nom_de_fichier(rapport.titre, self.extension)
        return HttpResponse(
            fichier,
            content_type=self.type_contenu,
            headers={"Content-Disposition": f'attachment; filename="{nom}"'},
        )


class RapportPdf(RapportFichier):
    module = pdf
    extension = "pdf"
    type_contenu = "application/pdf"


class RapportExcel(RapportFichier):
    module = excel
    extension = "xlsx"
    type_contenu = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
