import { inject } from '@angular/core';
import { HttpInterceptorFn } from '@angular/common/http';
import { CanActivateFn, Router } from '@angular/router';
import Keycloak from 'keycloak-js';
import { from, switchMap } from 'rxjs';

export const keycloak = new Keycloak({
  url: 'http://localhost:8180',
  realm: 'SkyCast',
  clientId: 'skycast-front'
});

// Lancé une seule fois, au démarrage du front
export function demarrerKeycloak() {
  return keycloak
    .init({ pkceMethod: 'S256', checkLoginIframe: false })
    .catch(erreur => {
      console.error('Keycloak', erreur);
      return false;
    });
}

export function deconnecter() {
  keycloak.logout({ redirectUri: window.location.origin + '/' });
}

const clientsAdmin = ['apiGateway', 'prevision-service', 'station-service', 'releve-service', 'rapport-service'];

export function espaceGuard(espace: 'user' | 'admin'): CanActivateFn {
  return (_, state) => {
    if (!keycloak.authenticated) {
      return keycloak.login({ redirectUri: window.location.origin + state.url }).then(() => false);
    }
    if (espace === 'user') return true;

    const acces = [keycloak.realmAccess, ...clientsAdmin.map(id => keycloak.resourceAccess?.[id])];
    const admin = acces.some(source => source?.roles?.some(role => role.toLowerCase() === 'admin'));
    return admin || inject(Router).parseUrl('/acces-refuse');
  };
}

// Protège une page : connexion obligatoire + un des rôles demandés
export function roleGuard(...roles: string[]): CanActivateFn {
  return (route, state) => {
    const router = inject(Router);

    if (!keycloak.authenticated) {
      return keycloak
        .login({ redirectUri: window.location.origin + state.url })
        .then(() => false);
    }
    if (roles.some(role => keycloak.hasResourceRole(role, 'prevision-service'))) {
      return true;
    }
    alert("Vous n'avez pas le rôle nécessaire pour cette page.");
    return router.parseUrl('/previsions');
  };
}

// Ajoute le token à chaque appel vers le back
export const tokenInterceptor: HttpInterceptorFn = (requete, next) => {
  if (!keycloak.authenticated || !requete.url.startsWith('/api/')) {
    return next(requete);
  }
  // Renouvelle le token s'il expire dans moins de 30 secondes
  return from(keycloak.updateToken(30).catch(() => keycloak.login())).pipe(
    switchMap(() => next(requete.clone({
      setHeaders: { Authorization: `Bearer ${keycloak.token}` }
    })))
  );
};
