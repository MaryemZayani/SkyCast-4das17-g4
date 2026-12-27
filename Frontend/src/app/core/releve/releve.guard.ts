import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { keycloak } from '../auth/keycloak';

// Protège les pages de Relevé : connexion obligatoire + un rôle de releve-service
export function releveGuard(...roles: string[]): CanActivateFn {
  return (route, state) => {
    const router = inject(Router);

    if (!keycloak.authenticated) {
      return keycloak
        .login({ redirectUri: window.location.origin + state.url })
        .then(() => false);
    }
    // Le back accepte les rôles du client releve-service et ceux du realm
    if (roles.some(role => keycloak.hasResourceRole(role, 'releve-service')
      || keycloak.hasRealmRole(role.toUpperCase()))) {
      return true;
    }
    alert("Vous n'avez pas le rôle nécessaire pour cette page.");
    return router.parseUrl('/');
  };
}
