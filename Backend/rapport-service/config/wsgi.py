import os

from django.core.wsgi import get_wsgi_application

os.environ.setdefault("DJANGO_SETTINGS_MODULE", "config.settings")

application = get_wsgi_application()

# Ce fichier est chargé seulement quand le serveur démarre (pas pendant un migrate) :
# c'est donc le bon endroit pour s'inscrire dans Eureka.
from rapports.clients.eureka import demarrer_inscription  # noqa: E402

demarrer_inscription()
