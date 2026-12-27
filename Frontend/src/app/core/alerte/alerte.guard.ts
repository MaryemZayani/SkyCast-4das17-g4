import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { keycloak } from '../auth/keycloak';

// Pages d'Alerte : connexion obligatoire + un rôle du realm (ADMIN ou USER)
export function alerteGuard(...roles: string[]): CanActivateFn {
  return (route, state) => {
    const router = inject(Router);
    if (!keycloak.authenticated) {
      return keycloak.login({ redirectUri: window.location.origin + state.url }).then(() => false);
    }
    if (roles.some(role => keycloak.hasRealmRole(role))) return true;
    alert('Vous n’avez pas le rôle nécessaire pour cette page.');
    return router.parseUrl('/alertes');
  };
}
