"""Vérifie les tokens de Keycloak, comme oauth2ResourceServer dans les services Spring."""

from dataclasses import dataclass, field
from functools import lru_cache

import jwt
from django.conf import settings
from drf_spectacular.extensions import OpenApiAuthenticationExtension
from rest_framework.authentication import BaseAuthentication
from rest_framework.exceptions import AuthenticationFailed

from .erreurs import ServiceIndisponible


@dataclass
class Utilisateur:
    id: str
    nom: str
    roles: set = field(default_factory=set)
    is_authenticated: bool = True

    @property
    def est_admin(self):
        return "admin" in self.roles


@lru_cache(maxsize=1)
def _cles_keycloak():
    return jwt.PyJWKClient(settings.KEYCLOAK_JWKS, cache_keys=True, timeout=5)


def lire_roles(token):
    """Rôles du realm et du client rapport-service, sans tenir compte des majuscules."""
    roles = list((token.get("realm_access") or {}).get("roles") or [])
    client = (token.get("resource_access") or {}).get(settings.NOM_SERVICE) or {}
    roles += client.get("roles") or []
    return {str(role).lower() for role in roles}


def verifier_token(jeton):
    try:
        cle = _cles_keycloak().get_signing_key_from_jwt(jeton)
        token = jwt.decode(
            jeton,
            cle.key,
            algorithms=["RS256"],
            issuer=settings.KEYCLOAK_ISSUER,
            leeway=30,
            options={"verify_aud": False, "require": ["exp", "iss", "sub"]},
        )
    except jwt.PyJWKClientConnectionError as erreur:
        raise ServiceIndisponible("Keycloak ne répond pas.") from erreur
    except jwt.ExpiredSignatureError as erreur:
        raise AuthenticationFailed("Votre session a expiré. Reconnectez-vous.") from erreur
    except jwt.PyJWTError as erreur:
        raise AuthenticationFailed("Token invalide.") from erreur

    return Utilisateur(
        id=token["sub"],
        nom=token.get("preferred_username", token["sub"]),
        roles=lire_roles(token),
    )


class KeycloakAuthentication(BaseAuthentication):
    def authenticate(self, request):
        type_jeton, _, jeton = request.headers.get("Authorization", "").partition(" ")
        if type_jeton.lower() != "bearer" or not jeton:
            return None
        return verifier_token(jeton.strip()), jeton.strip()

    def authenticate_header(self, request):
        return "Bearer"


class KeycloakScheme(OpenApiAuthenticationExtension):
    """Ajoute le bouton Authorize dans Swagger."""

    target_class = "rapports.authentification.KeycloakAuthentication"
    name = "keycloak"

    def get_security_definition(self, auto_schema):
        return {"type": "http", "scheme": "bearer", "bearerFormat": "JWT"}
