import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { keycloak } from './keycloak';

@Component({
  imports: [RouterLink],
  template: `
    <main class="panel">
      <img src="/logo.svg" width="84" alt="SkyCast">
      <h1>Accès refusé</h1>
      <p>Ce compte ne dispose pas du rôle administrateur.</p>
      <div class="actions">
        <a class="outline" routerLink="/">Retour à l'accueil</a>
        <button type="button" class="button" (click)="changerCompte()">Changer de compte</button>
      </div>
    </main>
  `,
  styles: `
    main { width: min(520px, 92%); margin: 10vh auto; text-align: center; }
    .actions { justify-content: center; margin-top: 24px; }
  `
})
export class AccesRefuse {
  changerCompte() {
    return keycloak.logout({ redirectUri: window.location.origin + '/admin/dashboard' });
  }
}
