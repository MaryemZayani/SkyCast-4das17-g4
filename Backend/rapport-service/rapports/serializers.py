from datetime import timedelta

from django.utils import timezone
from rest_framework import serializers

from .analyses.tables import Filtres
from .models import Rapport

PERIODE_PAR_DEFAUT = 30
PERIODE_MAXIMALE = 366


class FiltresSerializer(serializers.Serializer):
    """Les filtres acceptés par toutes les statistiques."""

    villeId = serializers.CharField(required=False, allow_blank=True, max_length=64, help_text="Id de la ville")
    stationId = serializers.IntegerField(required=False, min_value=1, help_text="Id de la station")
    debut = serializers.DateField(required=False, help_text="Premier jour, 30 jours avant la fin par défaut")
    fin = serializers.DateField(required=False, help_text="Dernier jour, aujourd'hui par défaut")

    def validate(self, donnees):
        fin = donnees.get("fin")
        debut = donnees.get("debut")
        if fin is None:
            fin = max(timezone.localdate(), debut) if debut else timezone.localdate()
        if debut is None:
            debut = fin - timedelta(days=PERIODE_PAR_DEFAUT - 1)
        if debut > fin:
            raise serializers.ValidationError("La date de début doit être avant la date de fin.")
        if (fin - debut).days >= PERIODE_MAXIMALE:
            raise serializers.ValidationError("La période ne peut pas dépasser un an.")
        return {**donnees, "debut": debut, "fin": fin}

    def filtres(self):
        donnees = self.validated_data
        return Filtres(
            debut=donnees["debut"],
            fin=donnees["fin"],
            ville_id=donnees.get("villeId", ""),
            station_id=donnees.get("stationId"),
        )


class RapportDemandeSerializer(FiltresSerializer):
    titre = serializers.CharField(max_length=150)


class RapportSerializer(serializers.ModelSerializer):
    """Un rapport dans une liste, sans son contenu."""

    villeId = serializers.CharField(source="ville_id")
    stationId = serializers.IntegerField(source="station_id", allow_null=True)
    debut = serializers.DateField(source="date_debut")
    fin = serializers.DateField(source="date_fin")
    creePar = serializers.CharField(source="cree_par")
    creeLe = serializers.DateTimeField(source="cree_le")

    class Meta:
        model = Rapport
        fields = ["id", "titre", "villeId", "ville", "stationId", "station", "debut", "fin", "creePar", "creeLe"]


class RapportDetailSerializer(RapportSerializer):
    class Meta(RapportSerializer.Meta):
        fields = [*RapportSerializer.Meta.fields, "contenu"]
