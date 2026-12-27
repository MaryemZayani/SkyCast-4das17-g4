import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { deconnecter, keycloak } from '../../../core/auth/keycloak';
import { Releve, ReleveService, Station } from '../../../core/releve/releve.service';
import { DernieresMesures } from '../../../shared/releve/dernieres/dernieres';
import { TableauReleves } from '../../../shared/releve/tableau/tableau';
import { dateDuJour } from '../../../shared/prevision/outils';
import { messageErreur } from '../../../shared/releve/outils';

// Un champ numérique vide vaut null
type Formulaire = Omit<Releve, 'stationId'> & { stationId: number | null };

// Administrateur : consulter, ajouter, modifier et supprimer
@Component({
  selector: 'app-releves',
  imports: [FormsModule, DernieresMesures, TableauReleves],
  templateUrl: './releves.html',
  styleUrls: [
    '../../../shared/prevision/prevision.css',
    '../../../shared/releve/releve.css',
    './releves.css'
  ],
  host: { '(document:keydown.escape)': 'fermer()' }
})
export class RelevesPage implements OnInit {
  private releveService = inject(ReleveService);

  utilisateur: string = keycloak.tokenParsed?.['preferred_username'] ?? '';
  deconnecter = deconnecter;

  releves = signal<Releve[]>([]);
  stations = signal<Station[]>([]);
  succes = signal('');
  erreur = signal('');
  envoi = signal(false);
  private minuteur?: ReturnType<typeof setTimeout>;

  formulaireOuvert = signal(false);
  formulaire: Formulaire = this.formulaireVide();

  ngOnInit() {
    this.charger();
    this.releveService.getStations().subscribe({
      next: stations => this.stations.set(stations),
      error: () => this.stations.set([])
    });
  }

  charger() {
    this.releveService.getAll().subscribe({
      next: releves => this.releves.set(releves),
      error: erreur => this.echec(erreur)
    });
  }

  // ----- Ajouter et modifier -----
  ouvrirAjout() {
    this.effacerMessages();
    this.formulaire = this.formulaireVide();
    this.formulaireOuvert.set(true);
  }

  ouvrirModification(r: Releve) {
    this.effacerMessages();
    this.formulaire = { ...r, dateReleve: r.dateReleve?.slice(0, 16) ?? '' };
    this.formulaireOuvert.set(true);
  }

  // Bouton Annuler, clic à côté ou touche Échap
  fermer() {
    this.formulaireOuvert.set(false);
    this.erreur.set('');
  }

  enregistrer() {
    this.effacerMessages();
    const probleme = this.verifier();
    if (probleme) {
      this.erreur.set(probleme);
      return;
    }

    const { id, ...champs } = this.formulaire;
    const releve = champs as Releve;
    const requete = id === undefined
      ? this.releveService.ajouter(releve)
      : this.releveService.modifier(id, releve);

    this.envoi.set(true);
    requete.subscribe({
      next: () => {
        this.formulaireOuvert.set(false);
        if (id === undefined) {
          this.reussite('Relevé ajouté.');
        } else if (releve.resumeJournalier) {
          this.reussite('Relevé modifié. Pensez à recalculer le résumé du jour dans Statistiques.');
        } else {
          this.reussite('Relevé modifié.');
        }
      },
      error: erreur => this.echec(erreur, 'Cette station ou ce relevé n\'existe pas.')
    });
  }

  // ----- Supprimer -----
  supprimer(r: Releve) {
    this.effacerMessages();
    this.releveService.supprimer(r.id!).subscribe({
      next: () => this.reussite('Relevé supprimé.'),
      error: erreur => this.echec(erreur, 'Ce relevé a déjà été supprimé.')
    });
  }

  // ----- Outils -----
  private formulaireVide(): Formulaire {
    return {
      stationId: null,
      dateReleve: `${dateDuJour()}T${new Date().toTimeString().slice(0, 5)}`,
      temperature: null,
      humidite: null,
      vitesseVent: null,
      directionVent: null,
      pression: null
    };
  }

  private verifier() {
    const f = this.formulaire;
    if (!f.stationId) {
      return 'Choisissez une station.';
    }
    if (!f.dateReleve) {
      return 'Choisissez une date et une heure.';
    }
    if (f.temperature === null || f.humidite === null || f.vitesseVent === null
      || f.directionVent === null || f.pression === null) {
      return 'Remplissez toutes les mesures.';
    }
    if (f.humidite < 0 || f.humidite > 100) {
      return "L'humidité doit être entre 0 et 100 %.";
    }
    if (f.vitesseVent < 0) {
      return 'La vitesse du vent ne peut pas être négative.';
    }
    if (f.directionVent < 0 || f.directionVent > 360) {
      return 'La direction du vent doit être entre 0 et 360 degrés.';
    }
    if (f.pression <= 0) {
      return 'La pression doit être positive.';
    }
    return '';
  }

  private effacerMessages() {
    this.succes.set('');
    this.erreur.set('');
  }

  private reussite(message: string) {
    this.envoi.set(false);
    this.succes.set(message);
    // Le message disparaît tout seul après 5 secondes
    clearTimeout(this.minuteur);
    this.minuteur = setTimeout(() => this.succes.set(''), 5000);
    this.charger();
  }

  private echec(erreur: HttpErrorResponse, introuvable?: string) {
    this.envoi.set(false);
    this.erreur.set(messageErreur(erreur, introuvable));
  }
}
