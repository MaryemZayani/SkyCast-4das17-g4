import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { AlerteService, Notif, erreur } from '../../../core/alerte/alerte.service';

@Component({
  selector: 'app-notifications',
  imports: [FormsModule, DatePipe],
  template: `
  <section class="content">
    <h1>Mes notifications</h1>
    <p>{{ message() }}</p>
    <article class="panel">
      <div class="actions">
        <label>Mon numéro <input type="number" [(ngModel)]="uid" (change)="charger()"></label>
        <button class="button" (click)="charger()">Actualiser</button>
      </div>
      <table>
        <tr><th>Date</th><th>Canal</th><th>Alerte</th></tr>
        @for (n of liste(); track n.id) {
          <tr><td>{{ n.dateEnvoi | date:'dd/MM/yyyy HH:mm' }}</td><td>{{ n.canal }}</td><td>{{ n.alerteId }}</td></tr>
        } @empty { <tr><td colspan="3">Aucune notification.</td></tr> }
      </table>
    </article>
  </section>`
})
export class Notifications {
  private api = inject(AlerteService);
  liste = signal<Notif[]>([]);
  message = signal('');
  uid = 1;
  constructor() { this.charger(); }
  charger() { this.api.call<Notif[]>('GET', `notifications?utilisateurId=${this.uid}`).subscribe({ next: d => this.liste.set(d), error: e => this.message.set(erreur(e)) }); }
}
