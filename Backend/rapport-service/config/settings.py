import os
from pathlib import Path

from dotenv import load_dotenv

BASE_DIR = Path(__file__).resolve().parent.parent
load_dotenv(BASE_DIR / ".env")

# ----- Application -----
NOM_SERVICE = "rapport-service"
PORT = int(os.getenv("PORT", "8099"))

DEBUG = os.getenv("DEBUG", "true").lower() == "true"
SECRET_KEY = os.getenv("SECRET_KEY", "cle-de-developpement-a-changer")
ALLOWED_HOSTS = os.getenv(
    "ALLOWED_HOSTS", "localhost,127.0.0.1,rapport-service,host.docker.internal"
).split(",")

INSTALLED_APPS = [
    "django.contrib.contenttypes",
    "django.contrib.auth",
    "rest_framework",
    "drf_spectacular",
    "rapports",
]

MIDDLEWARE = [
    "django.middleware.security.SecurityMiddleware",
    "django.middleware.common.CommonMiddleware",
]

ROOT_URLCONF = "config.urls"
WSGI_APPLICATION = "config.wsgi.application"
APPEND_SLASH = False

TEMPLATES = [
    {
        "BACKEND": "django.template.backends.django.DjangoTemplates",
        "APP_DIRS": True,
    }
]

LANGUAGE_CODE = "fr"
TIME_ZONE = "Africa/Tunis"
USE_TZ = True
DEFAULT_AUTO_FIELD = "django.db.models.BigAutoField"

# ----- Base de données : seulement les rapports enregistrés -----
if os.getenv("DB_NAME"):
    DATABASES = {
        "default": {
                        "ENGINE": "django.db.backends." + os.getenv("DB_ENGINE", "postgresql"),
            "NAME": os.environ["DB_NAME"],
            "USER": os.getenv("DB_USER", "postgres"),
            "PASSWORD": os.getenv("DB_PASSWORD", ""),
            "HOST": os.getenv("DB_HOST", "localhost"),
            "PORT": os.getenv("DB_PORT", "5432"),
        }
    }
else:
    DATABASES = {
        "default": {
            "ENGINE": "django.db.backends.sqlite3",
            "NAME": BASE_DIR / "db.sqlite3",
        }
    }

# ----- API REST -----
REST_FRAMEWORK = {
    "DEFAULT_AUTHENTICATION_CLASSES": ["rapports.authentification.KeycloakAuthentication"],
    "DEFAULT_PERMISSION_CLASSES": ["rapports.permissions.UserOuAdmin"],
    "DEFAULT_RENDERER_CLASSES": ["rest_framework.renderers.JSONRenderer"],
    "DEFAULT_PARSER_CLASSES": ["rest_framework.parsers.JSONParser"],
    "DEFAULT_SCHEMA_CLASS": "drf_spectacular.openapi.AutoSchema",
    "EXCEPTION_HANDLER": "rapports.erreurs.gerer_erreur",
}

SPECTACULAR_SETTINGS = {
    "TITLE": "Rapport Service API",
    "DESCRIPTION": "Statistiques de la plateforme SkyCast et rapports PDF et Excel",
    "VERSION": "1.0.0",
    "SERVERS": [{"url": "/"}],
}

# ----- Keycloak -----
KEYCLOAK_ISSUER = os.getenv("KEYCLOAK_ISSUER", "http://localhost:8180/realms/SkyCast")
KEYCLOAK_JWKS = os.getenv(
    "KEYCLOAK_JWKS", f"{KEYCLOAK_ISSUER}/protocol/openid-connect/certs"
)

# ----- Eureka -----
EUREKA_URL = os.getenv("EUREKA_URL", "http://localhost:8761/eureka").rstrip("/")
EUREKA_HOTE = os.getenv("EUREKA_HOTE", "localhost")

# Adresses utilisées seulement si Eureka ne répond pas
ADRESSES_DE_SECOURS = {
    "ville-service": os.getenv("VILLE_URL", "http://localhost:8082"),
    "station-service": os.getenv("STATION_URL", "http://localhost:8083"),
    "releve-service": os.getenv("RELEVE_URL", "http://localhost:8084"),
    "prevision-service": os.getenv("PREVISION_URL", "http://localhost:8085"),
    "alerte-service": os.getenv("ALERTE_URL", "http://localhost:8086"),
}

# Durée pendant laquelle les données lues sont réutilisées, en secondes
DUREE_CACHE = int(os.getenv("DUREE_CACHE", "30"))

# ----- RabbitMQ -----
RABBITMQ_HOST = os.getenv("RABBITMQ_HOST", "localhost")
RABBITMQ_USER = os.getenv("RABBITMQ_USER", "guest")
RABBITMQ_PASSWORD = os.getenv("RABBITMQ_PASSWORD", "guest")

LOGGING = {
    "version": 1,
    "disable_existing_loggers": False,
    "handlers": {"console": {"class": "logging.StreamHandler"}},
    "loggers": {"rapports": {"handlers": ["console"], "level": "INFO"}},
}
