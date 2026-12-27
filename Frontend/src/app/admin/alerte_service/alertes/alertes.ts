import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Alerte, AlerteService, NIVEAUX, Regle, TYPES, erreur } from '../../../core/alerte/alerte.service';

@Component({
  selector: 'app-alertes',
  imports: [FormsModule],
  templateUrl: './alertes.html',
  styleUrl: './alertes.css'
})
export class AlertesPage {
  api = inject(AlerteService);
  types = TYPES; niveaux = NIVEAUX;
  alertes = signal<Alerte[]>([]);
  regles = signal<Regle[]>([]);
  villes = signal<{ id: string; nom: string }[]>([]);
  message = signal('');
  onglet: 'alertes' | 'regles' = 'alertes';
  recherche = ''; niveau = ''; statut = '';
  alerte: Alerte | null = null;   // formulaire ouvert si non null
  regle: Regle | null = null;

  constructor() { this.charger(); }

  charger() {
    this.message.set('');
    const error = (e: any) => this.message.set(erreur(e));
    this.api.call<Alerte[]>('GET', 'alertes').subscribe({ next: d => this.alertes.set(d), error });
    this.api.call<Regle[]>('GET', 'regles-alerte').subscribe({ next: d => this.regles.set(d), error });
    this.api.call<{ id: string; nom: string }[]>('GET', 'villes').subscribe({ next: d => this.villes.set(d), error });
  }

  nomVille(id: string) { return this.villes().find(v => v.id === id)?.nom ?? id; }
  actives() { return this.alertes().filter(a => a.statut === 'ACTIVE'); }
  rouges() { return this.actives().filter(a => a.niveau === 'ROUGE').length; }
  villesTouchees() { return new Set(this.actives().map(a => a.villeId)).size; }
  reglesActives() { return this.regles().filter(r => r.actif).length; }

  filtrees() {
    const q = this.recherche.toLowerCase();
    return this.alertes().filter(a =>
      (!this.niveau || a.niveau === this.niveau) &&
      (!this.statut || a.statut === this.statut) &&
      `${this.nomVille(a.villeId)} ${a.type} ${a.message}`.toLowerCase().includes(q));
  }
  reinitialiser() { this.recherche = this.niveau = this.statut = ''; }

  nouveau() {
    this.message.set('');
    if (this.onglet === 'alertes') this.alerte = { type: 'CANICULE', niveau: 'ORANGE', statut: 'ACTIVE', message: '', villeId: '' };
    else this.regle = { type: 'CANICULE', parametre: 'temperature', operateur: '>', seuil: 40, niveauAlerte: 'ORANGE', actif: true };
  }
  fermer() { this.alerte = this.regle = null; this.message.set(''); }

  private envoyer(method: string, url: string, body?: unknown) {
    this.message.set('');
    this.api.call(method, url, body).subscribe({
      next: () => { this.fermer(); this.charger(); },
      error: e => this.message.set(erreur(e))
    });
  }
  private enregistrer(base: string, o: { id?: string }) {
    this.envoyer(o.id ? 'PUT' : 'POST', o.id ? `${base}/${o.id}` : base, o);
  }
  enregistrerAlerte() { this.enregistrer('alertes', this.alerte!); }
  enregistrerRegle() { this.enregistrer('regles-alerte', this.regle!); }
  terminer(a: Alerte) { this.envoyer('PUT', `alertes/${a.id}`, { ...a, statut: 'TERMINEE' }); }
  supprimer(url: string) { if (confirm('Confirmer la suppression ?')) this.envoyer('DELETE', url); }
}
