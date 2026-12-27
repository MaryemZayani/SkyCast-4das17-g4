import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { keycloak } from '../auth/keycloak';

// Mêmes règles que le back : un rôle du realm ou du client rapport-service
export function rapportGuard(...roles: string[]): CanActivateFn {
  return (route, state) => {
    const router = inject(Router);

    if (!keycloak.authenticated) {
      return keycloak
        .login({ redirectUri: window.location.origin + state.url })
        .then(() => false);
    }
    const possede = roles.some(role => [role, role.toUpperCase()].some(nom =>
      keycloak.hasRealmRole(nom) || keycloak.hasResourceRole(nom, 'rapport-service')));
    if (possede) {
      return true;
    }
    alert("Vous n'avez pas le rôle nécessaire pour cette page.");
    return router.parseUrl('/');
  };
}
