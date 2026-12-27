import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { Alerte, AlerteService, NIVEAUX, erreur } from '../../../core/alerte/alerte.service';

@Component({
  selector: 'app-alertes',
  imports: [FormsModule, DatePipe],
  styleUrl: '../../../core/alerte/pages.css',
  template: `
  <section class="page">
    <header>
      <div><small>VIGILANCE MÉTÉO</small><h1>Alertes en cours</h1></div>
      <button class="light" (click)="charger()">↻ Actualiser</button>
    </header>
    <div class="panel filters">
      <label>Rechercher<input placeholder="Ville, type ou message" [(ngModel)]="recherche"></label>
      <label>Niveau<select [(ngModel)]="niveau"><option value="">Tous les niveaux</option>@for (n of niveaux; track n) { <option>{{ n }}</option> }</select></label>
    </div>
    @if (message()) { <p class="error">{{ message() }}</p> }
    <div class="grid">
      @for (a of filtrees(); track a.id) {
        <article [class]="'card ' + a.niveau">
          <span [class]="'badge ' + a.niveau">● Vigilance {{ a.niveau }}</span>
          <h2>{{ nomVille(a.villeId) }}</h2>
          <strong>{{ a.type }}</strong>
          <p>{{ a.message }}</p>
          <em>Depuis le {{ a.dateDebut | date:'dd/MM/yyyy HH:mm' }}</em>
        </article>
      } @empty { <p>Aucune alerte en cours.</p> }
    </div>
  </section>`
})
export class AlertesPage {
  private api = inject(AlerteService);
  niveaux = NIVEAUX;
  alertes = signal<Alerte[]>([]);
  villes = signal<{ id: string; nom: string }[]>([]);
  message = signal('');
  recherche = ''; niveau = '';

  constructor() { this.charger(); }

  charger() {
    this.message.set('');
    const error = (e: any) => this.message.set(erreur(e));
    this.api.actives().subscribe({ next: d => this.alertes.set(d), error });
    this.api.call<{ id: string; nom: string }[]>('GET', 'villes').subscribe({ next: d => this.villes.set(d), error });
  }
  nomVille(id: string) { return this.villes().find(v => v.id === id)?.nom ?? 'Ville inconnue'; }
  filtrees() {
    const q = this.recherche.toLowerCase();
    return this.alertes().filter(a => (!this.niveau || a.niveau === this.niveau) &&
      `${this.nomVille(a.villeId)} ${a.type} ${a.message}`.toLowerCase().includes(q));
  }
}
