import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { deconnecter, keycloak } from '../../../core/auth/keycloak';
import { Comparaison, Prevision, PrevisionService } from '../../../core/prevision/prevision.service';
import { VilleService } from '../../../core/ville/ville.service';
import { ComparaisonsPrevisions } from '../../../shared/prevision/comparaisons/comparaisons';
import { SemainePrevisions } from '../../../shared/prevision/semaine/semaine';
import { TableauPrevisions } from '../../../shared/prevision/tableau/tableau';
import { CONDITIONS, Ville, condition, dateCourte, dateDuJour, dateLongue, messageErreur, nombre, nomVille } from '../../../shared/prevision/outils';

// Un champ numérique vide vaut null
interface Formulaire {
  id?: number;
  villeId: string;
  datePrevision: string;
  condition: string;
  temperatureMin: number | null;
  temperatureMax: number | null;
  probabilitePluie: number | null;
  vitesseVent: number | null;
}

// Administrateur : tout ce que voient le visiteur et l'utilisateur, plus la gestion
@Component({
  selector: 'app-previsions',
  imports: [FormsModule, SemainePrevisions, TableauPrevisions, ComparaisonsPrevisions],
  templateUrl: './previsions.html',
  styleUrls: ['../../../shared/prevision/prevision.css', './previsions.css'],
  host: { '(document:keydown.escape)': 'fermer()' }
})
export class PrevisionsPage implements OnInit {
  private previsionService = inject(PrevisionService);
  private villeService = inject(VilleService);

  utilisateur: string = keycloak.tokenParsed?.['preferred_username'] ?? '';
  deconnecter = deconnecter;
  conditions = CONDITIONS;
  condition = condition;
  dateLongue = dateLongue;
  dateCourte = dateCourte;
  nombre = nombre;
  nomVille = nomVille;

  onglets = ['gestion', 'semaine', 'comparaisons'];
  onglet = signal('gestion');
  villes = signal<Ville[]>([]);
  previsions = signal<Prevision[]>([]);
  comparaisons = signal<Comparaison[]>([]);
  succes = signal('');
  erreur = signal('');
  envoi = signal(false);
  private minuteur?: ReturnType<typeof setTimeout>;

  // Formulaire d'ajout et de modification
  formulaireOuvert = signal(false);
  formulaire: Formulaire = this.formulaireVide();

  // Prévision en cours de comparaison
  aComparer = signal<Prevision | undefined>(undefined);
  stationId: number | null = 1;

  // Tableau villes x 7 jours : ce qui est prêt et ce qui manque
  semaine = [0, 1, 2, 3, 4, 5, 6].map(i => dateDuJour(i));

  planning = computed(() => this.villes().map(ville => ({
    ville,
    jours: this.semaine.map(date => ({
      date,
      prevision: this.previsions().find(p => p.villeId === ville.id && p.datePrevision === date)
    }))
  })));

  manquantes = computed(() => this.planning()
    .reduce((total, ligne) => total + ligne.jours.filter(jour => !jour.prevision).length, 0));

  dejaComparees = computed(() => this.comparaisons().map(c => c.prevision.id!));

  ngOnInit() {
    this.villeService.getAll<Ville>('/api/villes').subscribe({
      next: villes => this.villes.set(villes),
      error: erreur => this.echec(erreur)
    });
    this.charger();
  }

  charger() {
    this.previsionService.getAll().subscribe({
      next: previsions => this.previsions.set(previsions),
      error: erreur => this.echec(erreur)
    });
    this.previsionService.getComparaisons().subscribe({
      next: comparaisons => this.comparaisons.set(comparaisons),
      error: erreur => this.echec(erreur)
    });
  }

  changerOnglet(nom: string) {
    this.effacerMessages();
    this.onglet.set(nom);
  }

  // ----- Ajouter et modifier -----
  // Sans paramètre : formulaire vide. Depuis le planning : ville et date déjà remplies
  ouvrirAjout(villeId = '', date = dateDuJour()) {
    this.effacerMessages();
    this.formulaire = { ...this.formulaireVide(), villeId, datePrevision: date };
    this.formulaireOuvert.set(true);
  }

  // Ferme le panneau (bouton Annuler, clic à côté ou touche Échap)
  fermer() {
    this.formulaireOuvert.set(false);
    this.aComparer.set(undefined);
    this.erreur.set('');
  }

  ouvrirModification(p: Prevision) {
    this.effacerMessages();
    this.formulaire = { ...p };
    this.formulaireOuvert.set(true);
  }

  enregistrer() {
    this.effacerMessages();
    const probleme = this.verifier();
    if (probleme) {
      this.erreur.set(probleme);
      return;
    }

    const { id, ...champs } = this.formulaire;
    const prevision = champs as Prevision;
    const requete = id === undefined
      ? this.previsionService.ajouter(prevision)
      : this.previsionService.modifier(id, prevision);

    this.envoi.set(true);
    requete.subscribe({
      next: () => {
        this.reussite(id === undefined ? 'Prévision ajoutée.' : 'Prévision modifiée.');
        this.formulaireOuvert.set(false);
      },
      error: erreur => this.echec(erreur)
    });
  }

  // ----- Supprimer -----
  supprimer(p: Prevision) {
    this.effacerMessages();
    this.previsionService.supprimer(p.id!).subscribe({
      next: () => this.reussite('Prévision supprimée.'),
      error: erreur => this.echec(erreur)
    });
  }

  // ----- Comparer avec une station -----
  ouvrirComparaison(p: Prevision) {
    this.effacerMessages();
    this.aComparer.set(p);
  }

  comparer() {
    this.effacerMessages();
    if (!this.stationId) {
      this.erreur.set('Indiquez le numéro de la station.');
      return;
    }
    this.envoi.set(true);
    this.previsionService.comparer(this.aComparer()!.id!, this.stationId).subscribe({
      next: () => {
        this.reussite('Comparaison enregistrée.');
        this.aComparer.set(undefined);
        this.onglet.set('comparaisons');
      },
      error: erreur => this.echec(erreur)
    });
  }

  supprimerComparaison(c: Comparaison) {
    this.effacerMessages();
    this.previsionService.supprimerComparaison(c.id).subscribe({
      next: () => this.reussite('Comparaison supprimée.'),
      error: erreur => this.echec(erreur)
    });
  }

  // ----- Outils -----
  private formulaireVide(): Formulaire {
    return {
      villeId: '',
      datePrevision: dateDuJour(),
      condition: 'ENSOLEILLE',
      temperatureMin: null,
      temperatureMax: null,
      probabilitePluie: 0,
      vitesseVent: null
    };
  }

  // Mêmes règles que PrevisionDTO dans le back
  private verifier() {
    const f = this.formulaire;
    if (!this.villes().some(ville => ville.id === f.villeId)) {
      return 'Choisissez une ville.';
    }
    if (!f.datePrevision) {
      return 'Choisissez une date.';
    }
    if (f.temperatureMin === null || f.temperatureMax === null
      || f.probabilitePluie === null || f.vitesseVent === null) {
      return 'Remplissez les températures et le vent.';
    }
    if (f.temperatureMax < f.temperatureMin) {
      return 'La température maximale doit être supérieure ou égale à la minimale.';
    }
    if (f.probabilitePluie < 0 || f.probabilitePluie > 100) {
      return 'Le risque de pluie doit être entre 0 et 100 %.';
    }
    if (f.vitesseVent < 0) {
      return 'La vitesse du vent ne peut pas être négative.';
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
    // Le message disparaît tout seul après 4 secondes
    clearTimeout(this.minuteur);
    this.minuteur = setTimeout(() => this.succes.set(''), 4000);
    this.charger();
  }

  private echec(erreur: HttpErrorResponse) {
    this.envoi.set(false);
    this.erreur.set(messageErreur(erreur));
  }
}
