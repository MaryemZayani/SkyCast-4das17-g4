import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Alerte, AlerteService, NIVEAUX, Regle, TYPES, erreur } from '../../../core/alerte/alerte.service';

const alerteVide = (): Alerte => ({ type: 'CANICULE', niveau: 'ORANGE', statut: 'ACTIVE', message: '', villeId: '' });
const regleVide = (): Regle => ({ type: 'CANICULE', parametre: 'temperature', operateur: '>', seuil: 40, niveauAlerte: 'ORANGE', actif: true });

@Component({
  selector: 'app-alertes',
  imports: [FormsModule],
  templateUrl: './alertes.html'
})
export class AlertesPage {
  api = inject(AlerteService);
  types = TYPES; niveaux = NIVEAUX;
  alertes = signal<Alerte[]>([]);
  regles = signal<Regle[]>([]);
  message = signal('');
  alerte = alerteVide();
  regle = regleVide();

  constructor() { this.charger(); }

  charger() {
    const error = (e: any) => this.message.set(erreur(e));
    this.api.call<Alerte[]>('GET', 'alertes').subscribe({ next: d => this.alertes.set(d), error });
    this.api.call<Regle[]>('GET', 'regles-alerte').subscribe({ next: d => this.regles.set(d), error });
  }

  private envoyer(method: string, url: string, body?: unknown, apres = () => {}) {
    this.message.set('');
    this.api.call(method, url, body).subscribe({
      next: () => { apres(); this.charger(); },
      error: e => this.message.set(erreur(e))
    });
  }

  // Sans id : création (POST). Avec id : modification (PUT).
  enregistrer(base: string, objet: { id?: string }, apres: () => void) {
    this.envoyer(objet.id ? 'PUT' : 'POST', objet.id ? `${base}/${objet.id}` : base, objet, apres);
  }
  enregistrerAlerte() { this.enregistrer('alertes', this.alerte, () => this.alerte = alerteVide()); }
  enregistrerRegle() { this.enregistrer('regles-alerte', this.regle, () => this.regle = regleVide()); }
  terminer(a: Alerte) { this.envoyer('PUT', `alertes/${a.id}`, { ...a, statut: 'TERMINEE' }); }
  supprimer(url: string) { if (confirm('Confirmer la suppression ?')) this.envoyer('DELETE', url); }
}
