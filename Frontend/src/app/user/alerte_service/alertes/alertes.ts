import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { catchError, forkJoin, map, of } from 'rxjs';
import { Abonnement, Alerte, AlerteService, TYPES, erreur } from '../../../core/alerte/alerte.service';
import { nomUtilisateur, numeroUtilisateur } from '../../../core/alerte/utilisateur';

@Component({
  selector: 'app-alertes',
  imports: [FormsModule],
  styleUrls: ['../../../core/alerte/pages.css'],
  styles: `
  .tabs{display:inline-flex;gap:8px;background:#fff;padding:6px;border-radius:16px;margin-bottom:20px}
  .tabs button{background:none;color:#40557a}
  .tabs .on{background:linear-gradient(90deg,#0a7de8,#2448e0);color:#fff}
  .ligne{display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap;border-top:1px solid #edf1f8;padding-top:10px}`,
  template: `
  <section class="page">
    <header><div><small>CONNECTÉ : {{ nom }}</small><h1>Alertes</h1></div></header>

    <nav class="tabs">
      <button [class.on]="onglet === 'actives'" (click)="onglet = 'actives'">Alertes en cours ({{ actives().length }})</button>
      <button [class.on]="onglet === 'abonnements'" (click)="onglet = 'abonnements'">Mes abonnements ({{ liste().length }})</button>
    </nav>

    @if (message()) { <p class="error">{{ message() }}</p> }

    @if (onglet === 'actives') {
      <div class="grid">
        @for (a of actives(); track a.id) {
          <article [class]="'card ' + a.niveau">
            <span [class]="'badge ' + a.niveau">● Vigilance {{ a.niveau }}</span>
            <h2>{{ nomVille(a.villeId) }}</h2>
            <strong>{{ a.type }}</strong>
            <p>{{ a.message }}</p>
            @if (abonnement(a.villeId, a.type); as ab) {
              @if (ab.actif) { <button class="soft" disabled>✓ Abonné</button> }
              @else { <button class="light" (click)="basculer(ab)">Réactiver mon abonnement</button> }
            } @else {
              <button class="primary" (click)="abonner(a.villeId, [a.type])">+ S’abonner</button>
            }
          </article>
        } @empty { <p>Aucune alerte en cours.</p> }
      </div>
    } @else {
      <div class="panel filters">
        <label>Ville<select [(ngModel)]="villeId"><option value="">Sélectionner une ville</option>@for (v of villes(); track v.id) { <option [value]="v.id">{{ v.nom }}</option> }</select></label>
        <label>Type d’alerte<select [(ngModel)]="type"><option value="TOUS">Tous les types</option>@for (x of types; track x) { <option [value]="x">{{ x }}</option> }</select></label>
        <button class="primary" (click)="ajouter()" [disabled]="!villeId">+ S’abonner</button>
      </div>
      <div class="grid">
        @for (g of parVille(); track g.villeId) {
          <article class="card">
            <h2>{{ nomVille(g.villeId) }}</h2>
            @for (ab of g.abonnements; track ab.id) {
              <div class="ligne">
                <strong>{{ ab.type }}</strong>
                <span [class]="'badge ' + (ab.actif ? 'VERT' : 'JAUNE')">● {{ab.actif ? 'Notifications activées' : 'Notifications en pause' }}</span>
                <span class="row">
                  <button class="soft" (click)="basculer(ab)">{{ ab.actif ? 'Suspendre' : 'Activer' }}</button>
                  <button class="danger" (click)="supprimer(ab)">Supprimer</button>
                </span>
              </div>
            }
          </article>
        } @empty { <p>Aucun abonnement.</p> }
      </div>
    }
  </section>`
})
export class AlertesPage {
  private api = inject(AlerteService);
  types = TYPES;
  onglet: 'actives' | 'abonnements' = 'actives';
  actives = signal<Alerte[]>([]);
  liste = signal<Abonnement[]>([]);
  villes = signal<{ id: string; nom: string }[]>([]);
  message = signal('');
  uid = numeroUtilisateur(); nom = nomUtilisateur(); villeId = ''; type = 'TOUS';

  constructor() {
    const error = (e: any) => this.message.set(erreur(e));
    this.api.actives().subscribe({ next: d => this.actives.set(d), error });
    this.api.call<{ id: string; nom: string }[]>('GET', 'villes').subscribe({ next: d => this.villes.set(d), error });
    this.charger();
  }

  charger() {
    this.api.call<Abonnement[]>('GET', `abonnements?utilisateurId=${this.uid}`)
      .subscribe({ next: d => this.liste.set(d), error: e => this.message.set(erreur(e)) });
  }
  nomVille(id: string) { return this.villes().find(v => v.id === id)?.nom ?? 'Ville inconnue'; }
  abonnement(villeId: string, type: string) { return this.liste().find(a => a.villeId === villeId && a.type === type); }
  parVille() {
    return [...new Set(this.liste().map(a => a.villeId))]
      .map(villeId => ({ villeId, abonnements: this.liste().filter(a => a.villeId === villeId) }));
  }

  ajouter() { this.abonner(this.villeId, this.type === 'TOUS' ? this.types : [this.type]); }

  // Un abonnement par type ; le back refuse un type sans règle active
  abonner(villeId: string, types: string[]) {
    this.message.set('');
    const nouveaux = types.filter(t => !this.abonnement(villeId, t));
    if (!nouveaux.length) { this.message.set('Vous êtes déjà abonné.'); return; }
    forkJoin(nouveaux.map(type =>
      this.api.call('POST', 'abonnements', { utilisateurId: this.uid, villeId, type, actif: true })
        .pipe(map(() => ''), catchError(e => of(erreur(e))))
    )).subscribe(resultats => {
      this.message.set(resultats.filter(r => r).join(' | '));
      this.charger();
    });
  }

  private envoyer(method: string, url: string, body?: unknown) {
    this.message.set('');
    this.api.call(method, url, body).subscribe({ next: () => this.charger(), error: e => this.message.set(erreur(e)) });
  }
  basculer(a: Abonnement) { this.envoyer('PUT', `abonnements/${a.id}`, { ...a, actif: !a.actif }); }
  supprimer(a: Abonnement) { if (confirm('Supprimer cet abonnement ?')) this.envoyer('DELETE', `abonnements/${a.id}`); }
}
