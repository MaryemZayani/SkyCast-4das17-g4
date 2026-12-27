import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { keycloak } from '../../../core/auth/keycloak';
import {
  Filtres, JourPrecision, Rapport, RapportService, Station, TableauDeBord, Ville
} from '../../../core/rapport/rapport.service';
import { dateCourte, dateDuJour, nombre } from '../../prevision/outils';
import { CourbeTemperatures } from '../temperatures/temperatures';

// Service commun Rapports et statistiques : le même écran pour user et admin.
// Le back choisit ce que chacun peut voir.
@Component({
  selector: 'app-espace-rapports',
  imports: [FormsModule, CourbeTemperatures],
  templateUrl: './espace.html',
  styleUrls: ['../../prevision/prevision.css', './espace.css']
})
export class EspaceRapports implements OnInit {
  private service = inject(RapportService);

  admin = input(false);
  utilisateur: string = keycloak.tokenParsed?.['preferred_username'] ?? '';
  dateCourte = dateCourte;

  onglet = signal<'statistiques' | 'rapports'>('statistiques');
  villes = signal<Ville[]>([]);
  stations = signal<Station[]>([]);
  donnees = signal<TableauDeBord | undefined>(undefined);
  rapports = signal<Rapport[]>([]);
  chargement = signal(true);
  envoi = signal(false);
  erreur = signal('');
  succes = signal('');
  aConfirmer = signal<number | undefined>(undefined);
  private minuteur?: ReturnType<typeof setTimeout>;
  private demande = 0;

  filtres: Filtres = { villeId: '', stationId: null, debut: dateDuJour(-29), fin: dateDuJour() };
  titre = '';

  periodes = [
    { texte: '7 jours', jours: 7 },
    { texte: '30 jours', jours: 30 },
    { texte: '90 jours', jours: 90 }
  ];
  niveaux = [
    { code: 'VERT', texte: 'Vert' },
    { code: 'JAUNE', texte: 'Jaune' },
    { code: 'ORANGE', texte: 'Orange' },
    { code: 'ROUGE', texte: 'Rouge' }
  ] as const;
  types: Record<string, string> = {
    CANICULE: 'Canicule', FROID: 'Froid', TEMPETE: 'Tempête',
    PLUIE_FORTE: 'Pluie forte', INONDATION: 'Inondation'
  };
  etats: Record<string, string> = {
    ACTIVE: 'Active', INACTIVE: 'Inactive', MAINTENANCE: 'En maintenance'
  };

  maximumAlertes = computed(() =>
    Math.max(1, ...(this.donnees()?.alertes.parType ?? []).map(t => t.total)));

  // Les 10 derniers jours comparés, sur une même échelle de température
  precision = computed(() => (this.donnees()?.precision.detail ?? []).slice(-10).reverse());
  private echelle = computed(() => {
    const valeurs = this.precision().flatMap(p => [p.prevuMin, p.prevuMax, p.mesure]);
    return { debut: Math.floor(Math.min(...valeurs)) - 1, fin: Math.ceil(Math.max(...valeurs)) + 1 };
  });

  ngOnInit() {
    this.service.getVilles().subscribe({
      next: villes => this.villes.set(villes),
      error: erreur => this.echec(erreur)
    });
    // Sans la liste des stations, le filtre par ville reste utilisable
    this.service.getStations().subscribe({
      next: stations => this.stations.set(stations),
      error: () => this.stations.set([])
    });
    this.charger();
    this.chargerRapports();
  }

  // ----- Statistiques -----
  charger() {
    this.erreur.set('');
    if (!this.filtres.debut || !this.filtres.fin || this.filtres.debut > this.filtres.fin) {
      this.erreur.set('La date de début doit être avant la date de fin.');
      return;
    }
    this.chargement.set(true);
    // Si on change vite de filtre, seule la dernière réponse est affichée
    const numero = ++this.demande;
    this.service.getTableauDeBord(this.filtres).subscribe({
      next: donnees => {
        if (numero === this.demande) {
          this.donnees.set(donnees);
          this.chargement.set(false);
        }
      },
      error: erreur => {
        if (numero === this.demande) {
          this.donnees.set(undefined);
          this.chargement.set(false);
          this.echec(erreur);
        }
      }
    });
  }

  choisirVille() {
    this.filtres.stationId = null;
    this.charger();
  }

  stationsDeLaVille() {
    return this.stations().filter(s => !this.filtres.villeId || s.villeId === this.filtres.villeId);
  }

  choisirPeriode(jours: number) {
    this.filtres.debut = dateDuJour(1 - jours);
    this.filtres.fin = dateDuJour();
    this.charger();
  }

  estPeriode(jours: number) {
    return this.filtres.fin === dateDuJour() && this.filtres.debut === dateDuJour(1 - jours);
  }

  // Une valeur absente s'affiche avec un tiret, jamais avec 0
  valeur(v: number | null, unite = '') {
    return v === null ? '–' : `${nombre(v)}${unite}`;
  }

  position(temperature: number) {
    const { debut, fin } = this.echelle();
    return (temperature - debut) / (fin - debut) * 100;
  }

  cle(p: JourPrecision) {
    return `${p.jour} ${p.ville}`;
  }

  // ----- Rapports -----
  chargerRapports() {
    this.service.getAll().subscribe({
      next: rapports => this.rapports.set(rapports),
      error: erreur => this.echec(erreur)
    });
  }

  creer() {
    this.erreur.set('');
    if (!this.titre.trim()) {
      this.erreur.set('Donnez un titre au rapport.');
      return;
    }
    this.envoi.set(true);
    this.service.creer(this.titre.trim(), this.filtres).subscribe({
      next: rapport => {
        this.rapports.set([rapport, ...this.rapports()]);
        this.titre = '';
        this.reussite('Rapport créé.');
      },
      error: erreur => this.echec(erreur)
    });
  }

  telecharger(rapport: Rapport, format: 'pdf' | 'excel') {
    this.erreur.set('');
    this.envoi.set(true);
    this.service.telecharger(rapport.id, format).subscribe({
      next: fichier => {
        const adresse = URL.createObjectURL(fichier);
        const lien = document.createElement('a');
        lien.href = adresse;
        lien.download = `${rapport.titre}.${format === 'pdf' ? 'pdf' : 'xlsx'}`;
        lien.click();
        setTimeout(() => URL.revokeObjectURL(adresse), 1000);
        this.envoi.set(false);
      },
      error: erreur => this.echec(erreur)
    });
  }

  supprimer(rapport: Rapport) {
    this.aConfirmer.set(undefined);
    this.service.supprimer(rapport.id).subscribe({
      next: () => {
        this.rapports.set(this.rapports().filter(r => r.id !== rapport.id));
        this.reussite('Rapport supprimé.');
      },
      error: erreur => this.echec(erreur)
    });
  }

  resumeFiltres() {
    const ville = this.villes().find(v => v.id === this.filtres.villeId)?.nom ?? 'Toutes les villes';
    const station = this.stations().find(s => s.id === this.filtres.stationId)?.nom;
    return `${station ? station + ', ' : ''}${ville}, du ${dateCourte(this.filtres.debut)} au ${dateCourte(this.filtres.fin)}`;
  }

  private reussite(message: string) {
    this.envoi.set(false);
    this.succes.set(message);
    clearTimeout(this.minuteur);
    this.minuteur = setTimeout(() => this.succes.set(''), 4000);
  }

  private echec(erreur: HttpErrorResponse) {
    this.envoi.set(false);
    if (typeof erreur.error?.message === 'string') {
      this.erreur.set(erreur.error.message);
    } else if (erreur.status === 401 || erreur.status === 403) {
      this.erreur.set("Votre compte n'a pas accès à ces données, ou votre session a expiré.");
    } else {
      this.erreur.set('Le service Rapports ne répond pas. Vérifiez que la Gateway et rapport-service sont lancés.');
    }
  }
}
