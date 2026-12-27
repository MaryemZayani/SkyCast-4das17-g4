from django.db import models


class Rapport(models.Model):
    """Un rapport garde une copie des statistiques au moment de sa création.

    Le PDF et le fichier Excel sont recréés à partir de cette copie : ils ne changent
    donc jamais, même si les données des autres services sont modifiées ensuite.
    """

    titre = models.CharField(max_length=150)
    ville_id = models.CharField(max_length=64, blank=True, default="")
    ville = models.CharField(max_length=150)
    station_id = models.BigIntegerField(null=True, blank=True)
    station = models.CharField(max_length=150)
    date_debut = models.DateField()
    date_fin = models.DateField()
    contenu = models.JSONField()
    # Identifiant et nom de l'utilisateur dans Keycloak
    auteur_id = models.CharField(max_length=64, db_index=True)
    cree_par = models.CharField(max_length=150)
    cree_le = models.DateTimeField(auto_now_add=True)

    class Meta:
        ordering = ["-cree_le"]

    def __str__(self):
        return self.titre
