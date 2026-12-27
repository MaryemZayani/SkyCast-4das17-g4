import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Alerte, AlerteService, Notif, erreur } from '../../../core/alerte/alerte.service';
import { nomUtilisateur, numeroUtilisateur } from '../../../core/alerte/utilisateur';

@Component({
  selector: 'app-notifications',
  imports: [DatePipe],
  styleUrl: '../../../core/alerte/pages.css',
  template: `
  <section class="page">
    <header>
      <div><small>CONNECTÉ : {{ nom }}</small><h1>Mes notifications</h1></div>
      <button class="light" (click)="charger()">↻ Actualiser</button>
    </header>
    @if (message()) { <p class="error">{{ message() }}</p> }
    <div class="grid">
      @for (n of liste(); track n.id) {
        <article [class]="'card ' + (alerte(n.alerteId)?.niveau ?? '')">
          @if (alerte(n.alerteId); as a) {
            <span [class]="'badge ' + a.niveau">● Vigilance {{ a.niveau }}</span>
            <h2>{{ nomVille(a.villeId) }} : {{ a.type }}</h2>
            <p>{{ a.message }}</p>
          } @else {
            <h2>Alerte terminée</h2>
            <p>Cette alerte n’est plus en cours.</p>
          }
          <em>Reçue le {{ n.dateEnvoi | date:'dd/MM/yyyy HH:mm' }}</em>
        </article>
      } @empty { <p>Aucune notification.</p> }
    </div>
  </section>`
})
export class Notifications {
  private api = inject(AlerteService);
  liste = signal<Notif[]>([]);
  actives = signal<Alerte[]>([]);
  villes = signal<{ id: string; nom: string }[]>([]);
  message = signal('');
  uid = numeroUtilisateur(); nom = nomUtilisateur();

  constructor() { this.charger(); }

  charger() {
    this.message.set('');
    const error = (e: any) => this.message.set(erreur(e));
    this.api.actives().subscribe({ next: d => this.actives.set(d), error });
    this.api.call<{ id: string; nom: string }[]>('GET', 'villes').subscribe({ next: d => this.villes.set(d), error });
    this.api.call<Notif[]>('GET', `notifications?utilisateurId=${this.uid}`).subscribe({ next: d => this.liste.set([...d].reverse()), error });
  }
  alerte(id: string) { return this.actives().find(a => a.id === id); }
  nomVille(id: string) { return this.villes().find(v => v.id === id)?.nom ?? 'Ville inconnue'; }
}
