from django.urls import path

from . import views

urlpatterns = [
    # Statistiques
    path("statistiques/tableau-de-bord", views.TableauDeBord.as_view()),
    path("statistiques/temperatures", views.Statistique.as_view(analyse="temperatures")),
    path("statistiques/precision", views.Statistique.as_view(analyse="precision")),
    path("statistiques/alertes", views.Statistique.as_view(analyse="alertes")),
    path("statistiques/stations", views.Statistique.as_view(analyse="stations")),
    path("statistiques/graphiques/<str:nom>", views.Graphique.as_view()),
    # Rapports
    path("rapports", views.RapportListe.as_view()),
    path("rapports/<int:rapport_id>", views.RapportDetail.as_view()),
    path("rapports/<int:rapport_id>/pdf", views.RapportPdf.as_view()),
    path("rapports/<int:rapport_id>/excel", views.RapportExcel.as_view()),
]
