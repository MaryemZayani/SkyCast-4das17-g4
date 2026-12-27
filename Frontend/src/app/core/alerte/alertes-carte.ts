import { Component, Input, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Alerte, AlerteService } from './alerte.service';

@Component({
  selector: 'app-alertes-carte',
  imports: [RouterLink],
  template: `
  <header><h3>Alertes actives ({{ alertes().length }})</h3><a [routerLink]="lien">Voir →</a></header>
  @for (a of alertes().slice(0, 4); track a.id) {
    <div [class]="'ligne ' + a.niveau">
      <div><b>{{ a.type }}</b><small>{{ nomVille(a.villeId) }} : {{ a.message }}</small></div>
      <em>{{ a.niveau }}</em>
    </div>
  } @empty { <p>{{ erreur() ? 'Alertes indisponibles.' : 'Aucune alerte en cours.' }}</p> }`,
  styles: `
  header,.ligne{display:flex;justify-content:space-between;align-items:center;gap:10px}
  h3{margin:0 0 14px}
  a{color:#0b5cc4;text-decoration:none}
  .ligne{padding:12px 14px;border-radius:14px;margin-bottom:10px;background:#eef5ff}
  .ligne div{display:grid;gap:2px}
  em{font-style:normal;font-weight:700;font-size:12px}
  .JAUNE{background:#fff9da}
  .ORANGE{background:#fff1de}
  .ROUGE{background:#ffe8ec}`
})
export class AlertesCarte {
  @Input() lien = '/alertes';
  private api = inject(AlerteService);
  alertes = signal<Alerte[]>([]);
  villes = signal<{ id: string; nom: string }[]>([]);
  erreur = signal(false);

  constructor() {
    this.api.actives().subscribe({ next: d => this.alertes.set(d), error: () => this.erreur.set(true) });
    this.api.call<{ id: string; nom: string }[]>('GET', 'villes').subscribe({ next: d => this.villes.set(d), error: () => {} });
  }
  nomVille(id: string) { return this.villes().find(v => v.id === id)?.nom ?? 'Ville inconnue'; }
}
