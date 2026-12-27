from django.urls import include, path
from drf_spectacular.views import SpectacularJSONAPIView, SpectacularSwaggerView

from rapports.views import Sante

urlpatterns = [
    path("actuator/health", Sante.as_view()),
    path("api/", include("rapports.urls")),
    # Même adresse que les services Spring, pour le Swagger unifié de la Gateway
    path(
        "v3/api-docs",
        SpectacularJSONAPIView.as_view(authentication_classes=[], permission_classes=[]),
        name="schema",
    ),
    path(
        "swagger-ui.html",
        SpectacularSwaggerView.as_view(
            url_name="schema", authentication_classes=[], permission_classes=[]
        ),
    ),
]
