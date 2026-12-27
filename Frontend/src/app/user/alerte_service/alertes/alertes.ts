import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Abonnement, AlerteService, TYPES, erreur } from '../../../core/alerte/alerte.service';
import { nomUtilisateur, numeroUtilisateur } from '../../../core/alerte/utilisateur';

@Component({
  selector: 'app-alertes',
  imports: [FormsModule],
  styleUrl: '../../../core/alerte/pages.css',
  template: `
  <section class="page">
    <header>
      <div><small>CONNECTÉ : {{ nom }}</small><h1>Mes abonnements</h1></div>
      <button class="light" (click)="api.logout()">Se déconnecter</button>
    </header>
    <div class="panel filters">
      <label>Ville<select [(ngModel)]="villeId"><option value="">Sélectionner une ville</option>@for (v of villes(); track v.id) { <option [value]="v.id">{{ v.nom }}</option> }</select></label>
      <label>Type d’alerte<select [(ngModel)]="type">@for (x of types; track x) { <option>{{ x }}</option> }</select></label>
      <button class="primary" (click)="ajouter()" [disabled]="!villeId">+ S’abonner</button>
    </div>
    @if (message()) { <p class="error">{{ message() }}</p> }
    <div class="panel">
      <table>
        <tr><th>Ville</th><th>Type</th><th>État</th><th>Actions</th></tr>
        @for (a of liste(); track a.id) {
          <tr>
            <td><strong>{{ nomVille(a.villeId) }}</strong></td><td>{{ a.type }}</td>
            <td><span [class]="'badge ' + (a.actif ? 'VERT' : 'JAUNE')">● {{ a.actif ? 'Actif' : 'En pause' }}</span></td>
            <td class="row">
              <button class="soft" (click)="basculer(a)">{{ a.actif ? 'Suspendre' : 'Activer' }}</button>
              <button class="danger" (click)="supprimer(a)">Supprimer</button>
            </td>
          </tr>
        } @empty { <tr><td colspan="4">Aucun abonnement.</td></tr> }
      </table>
    </div>
  </section>`
})
export class AlertesPage {
  api = inject(AlerteService);
  types = TYPES;
  liste = signal<Abonnement[]>([]);
  villes = signal<{ id: string; nom: string }[]>([]);
  message = signal('');
  uid = numeroUtilisateur(); nom = nomUtilisateur(); villeId = ''; type = TYPES[0];

  constructor() {
    this.charger();
    this.api.call<{ id: string; nom: string }[]>('GET', 'villes').subscribe({ next: d => this.villes.set(d), error: e => this.message.set(erreur(e)) });
  }
  nomVille(id: string) { return this.villes().find(v => v.id === id)?.nom ?? 'Ville inconnue'; }
  charger() { this.api.call<Abonnement[]>('GET', `abonnements?utilisateurId=${this.uid}`).subscribe({ next: d => this.liste.set(d), error: e => this.message.set(erreur(e)) }); }
  private envoyer(method: string, url: string, body?: unknown) {
    this.message.set('');
    this.api.call(method, url, body).subscribe({ next: () => this.charger(), error: e => this.message.set(erreur(e)) });
  }
  ajouter() { this.envoyer('POST', 'abonnements', { utilisateurId: this.uid, villeId: this.villeId, type: this.type, actif: true }); }
  basculer(a: Abonnement) { this.envoyer('PUT', `abonnements/${a.id}`, { ...a, actif: !a.actif }); }
  supprimer(a: Abonnement) { if (confirm('Supprimer cet abonnement ?')) this.envoyer('DELETE', `abonnements/${a.id}`); }
}
