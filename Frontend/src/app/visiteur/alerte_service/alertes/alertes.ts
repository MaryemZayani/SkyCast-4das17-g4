import { Component, inject, signal } from '@angular/core';
import { Alerte, AlerteService, erreur } from '../../../core/alerte/alerte.service';

@Component({
  selector: 'app-alertes',
  template: `
  <section class="content">
    <h1>Alertes en cours</h1>
    <p>{{ message() }}</p>
    <article class="panel"><table>
      <tr><th>Niveau</th><th>Type</th><th>Ville</th><th>Message</th></tr>
      @for (a of alertes(); track a.id) {
        <tr><td>{{ a.niveau }}</td><td>{{ a.type }}</td><td>{{ a.villeId }}</td><td>{{ a.message }}</td></tr>
      } @empty { <tr><td colspan="4">Aucune alerte active.</td></tr> }
    </table></article>
  </section>`
})
export class AlertesPage {
  alertes = signal<Alerte[]>([]);
  message = signal('');
  constructor() {
    inject(AlerteService).actives().subscribe({ next: d => this.alertes.set(d), error: e => this.message.set(erreur(e)) });
  }
}
