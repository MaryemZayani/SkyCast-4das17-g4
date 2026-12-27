import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Abonnement, AlerteService, TYPES, erreur } from '../../../core/alerte/alerte.service';

@Component({
  selector: 'app-alertes',
  imports: [FormsModule],
  template: `
  <section class="content">
    <h1>Mes abonnements aux alertes</h1>
    <p>{{ message() }}</p>
    <article class="panel">
      <div class="actions">
        <label>Mon numéro <input type="number" [(ngModel)]="uid" (change)="charger()"></label>
        <input placeholder="Id de la ville" [(ngModel)]="villeId">
        <select [(ngModel)]="type">@for (t of types; track t) { <option>{{ t }}</option> }</select>
        <button class="button" (click)="ajouter()" [disabled]="!villeId">S’abonner</button>
        <button class="outline" (click)="api.logout()">Se déconnecter</button>
      </div>
      <table>
        <tr><th>Ville</th><th>Type</th><th>État</th><th>Actions</th></tr>
        @for (a of liste(); track a.id) {
          <tr><td>{{ a.villeId }}</td><td>{{ a.type }}</td><td>{{ a.actif ? 'Actif' : 'En pause' }}</td>
            <td><button (click)="basculer(a)">{{ a.actif ? 'Suspendre' : 'Activer' }}</button>
              <button (click)="supprimer(a)">Supprimer</button></td></tr>
        } @empty { <tr><td colspan="4">Aucun abonnement.</td></tr> }
      </table>
    </article>
  </section>`
})
export class AlertesPage {
  api = inject(AlerteService);
  types = TYPES;
  liste = signal<Abonnement[]>([]);
  message = signal('');
  uid = 1; villeId = ''; type = TYPES[0];

  constructor() { this.charger(); }
  charger() { this.api.call<Abonnement[]>('GET', `abonnements?utilisateurId=${this.uid}`).subscribe({ next: d => this.liste.set(d), error: e => this.message.set(erreur(e)) }); }
  private envoyer(method: string, url: string, body?: unknown) {
    this.message.set('');
    this.api.call(method, url, body).subscribe({ next: () => this.charger(), error: e => this.message.set(erreur(e)) });
  }
  ajouter() { this.envoyer('POST', 'abonnements', { utilisateurId: this.uid, villeId: this.villeId, type: this.type, actif: true }); }
  basculer(a: Abonnement) { this.envoyer('PUT', `abonnements/${a.id}`, { ...a, actif: !a.actif }); }
  supprimer(a: Abonnement) { this.envoyer('DELETE', `abonnements/${a.id}`); }
}
