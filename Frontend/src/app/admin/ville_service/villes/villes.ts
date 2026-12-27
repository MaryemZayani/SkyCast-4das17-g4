import { Component, ElementRef, OnInit, inject, signal, viewChild } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { Observable, firstValueFrom, timeout } from 'rxjs';
import { keycloak } from '../../../core/auth/keycloak';
import {
  NiveauAlerte, Pays, Region, Ville, VilleSaisie, VilleService,
  messageErreur, niveaux, normaliser, numerosPages
} from '../../../core/ville/ville.service';
import { RegionsOnglet } from '../regions/regions';
import { PaysOnglet } from '../pays/pays';
import { FicheVille } from '../fiche/fiche';

function nouvelleVille(): VilleSaisie {
  return { nom: '', codePostal: '', latitude: null as unknown as number, longitude: null as unknown as number,
    fuseauHoraire: 'Africa/Tunis', population: null as unknown as number, regionId: '' };
}

@Component({
  selector: 'app-villes',
  imports: [FormsModule, RegionsOnglet, PaysOnglet, FicheVille],
  templateUrl: './villes.html',
  styleUrl: './villes.css'
})
export class VillesPage implements OnInit {
  private api = inject(VilleService);
  private dialogue = viewChild.required<ElementRef<HTMLDialogElement>>('dialogue');

  // Route /admin/villes : data.admin = true. Routes /user/villes : lecture seule.
  readonly admin = inject(ActivatedRoute).snapshot.data['admin'] === true;
  readonly connecte = !!keycloak.authenticated;
  // Les rôles de ville sont ceux du client apiGateway (comme la gateway et ville-service)
  readonly estAdmin = this.connecte && keycloak.hasResourceRole('admin', 'apiGateway');
  readonly gestion = this.admin && this.estAdmin;

  // Onglets visibles seulement sur /admin/villes
  onglet = signal<'villes' | 'regions' | 'pays'>('villes');

  niveaux = niveaux;
  codesNiveau = Object.keys(niveaux) as NiveauAlerte[];

  lignes = signal<Ville[]>([]);
  regions: Region[] = [];
  pays: Pays[] = [];
  nomRegion = new Map<string, string>();
  nomPays = new Map<string, string>();
  paysDeRegion = new Map<string, string>();

  chargement = signal(false);
  sauvegarde = signal(false);
  erreur = signal('');
  succes = signal('');
  erreurForm = signal('');

  recherche = '';
  filtrePays = '';
  filtreRegion = '';
  filtreNiveau = '';
  seulementAlertes = false;
  page = 1;
  taille = 8;
  numerosPages = numerosPages;

  // Tri par clic sur l'en-tête : colonne choisie et sens (1 croissant, -1 décroissant)
  tri: 'nom' | 'population' | 'stations' = 'nom';
  sens = 1;

  action: 'edition' | 'suppression' | 'detail' = 'detail';
  selection?: Ville;
  saisie = nouvelleVille();

  ngOnInit() { this.actualiser(); }

  changerOnglet(onglet: 'villes' | 'regions' | 'pays') {
    this.onglet.set(onglet);
    this.succes.set('');
    // Les régions ou pays ont pu changer : on recharge la liste des villes
    if (onglet === 'villes') this.actualiser();
  }

  connecter() {
    keycloak.login({ redirectUri: location.href }).catch(() =>
      this.erreur.set('Connexion à Keycloak impossible. Réessayez.'));
  }

  private lire<T>(requete: Observable<T>) {
    return firstValueFrom(requete.pipe(timeout(15000)));
  }

  async actualiser() {
    if (this.chargement()) return;
    this.chargement.set(true);
    this.erreur.set('');
    try {
      const [villes, regions, pays] = await Promise.all([
        this.lire(this.api.villes()),
        this.lire(this.api.regions()),
        this.lire(this.api.pays())
      ]);
      this.pays = pays.sort((a, b) => a.nom.localeCompare(b.nom, 'fr'));
      this.regions = regions.sort((a, b) => a.nom.localeCompare(b.nom, 'fr'));
      this.nomRegion = new Map(regions.map(r => [r.id, r.nom]));
      this.nomPays = new Map(pays.map(p => [p.id, p.nom]));
      this.paysDeRegion = new Map(regions.map(r => [r.id, r.paysId]));
      this.lignes.set(villes.sort((a, b) => a.nom.localeCompare(b.nom, 'fr')));
    } catch (e) {
      this.erreur.set(messageErreur(e));
    } finally {
      this.chargement.set(false);
    }
  }

  paysDe(v: Ville) { return this.nomPays.get(this.paysDeRegion.get(v.regionId) ?? '') ?? ''; }

  niveau(v: Ville): NiveauAlerte { return v.niveauAlerte ?? 'VERT'; }

  // Régions proposées dans le filtre, selon le pays choisi
  get regionsFiltre() {
    return this.filtrePays ? this.regions.filter(r => r.paysId === this.filtrePays) : this.regions;
  }

  get resultats() {
    const q = normaliser(this.recherche);
    return this.lignes().filter(v =>
      (!this.filtrePays || this.paysDeRegion.get(v.regionId) === this.filtrePays)
      && (!this.filtreRegion || v.regionId === this.filtreRegion)
      && (!this.filtreNiveau || this.niveau(v) === this.filtreNiveau)
      && (!this.seulementAlertes || this.niveau(v) !== 'VERT')
      && normaliser([v.nom, v.codePostal, this.nomRegion.get(v.regionId) ?? ''].join(' ')).includes(q))
      .sort((a, b) => this.sens * (
        this.tri === 'population' ? a.population - b.population
        : this.tri === 'stations' ? (a.nbStationsActives ?? 0) - (b.nbStationsActives ?? 0)
        : a.nom.localeCompare(b.nom, 'fr')));
  }

  trier(colonne: typeof this.tri) {
    this.sens = this.tri === colonne ? -this.sens : 1;
    this.tri = colonne;
    this.page = 1;
  }

  fleche(colonne: typeof this.tri) {
    return this.tri !== colonne ? '↕' : this.sens === 1 ? '↑' : '↓';
  }

  basculerAlertes() {
    this.seulementAlertes = !this.seulementAlertes;
    this.page = 1;
  }

  get enAlerte() { return this.lignes().filter(v => this.niveau(v) !== 'VERT').length; }
  get pourcentAlerte() { return this.lignes().length ? Math.round(this.enAlerte * 100 / this.lignes().length) : 0; }
  get habitants() { return this.lignes().reduce((total, v) => total + (v.population ?? 0), 0); }
  get villesEquipees() { return this.lignes().filter(v => (v.nbStationsActives ?? 0) > 0).length; }
  get stationsActives() { return this.lignes().reduce((total, v) => total + (v.nbStationsActives ?? 0), 0); }

  effacer() {
    this.recherche = this.filtrePays = this.filtreRegion = this.filtreNiveau = '';
    this.seulementAlertes = false;
    this.page = 1;
  }

  ouvrir(action: typeof this.action, ville?: Ville) {
    if (action !== 'detail' && !this.gestion) return;
    this.action = action;
    this.selection = ville;
    this.erreurForm.set('');
    this.succes.set('');
    this.dialogue().nativeElement.showModal();
  }

  editer(v?: Ville) {
    this.saisie = v
      ? { nom: v.nom, codePostal: v.codePostal, latitude: v.latitude, longitude: v.longitude,
          fuseauHoraire: v.fuseauHoraire, population: v.population, regionId: v.regionId }
      : { ...nouvelleVille(), regionId: this.filtreRegion };
    this.ouvrir('edition', v);
  }

  async enregistrer() {
    const s = this.saisie;
    s.nom = s.nom.trim();
    s.codePostal = s.codePostal.trim();
    s.fuseauHoraire = s.fuseauHoraire.trim();
    await this.valider(() => this.api.enregistrer(s, this.selection?.id),
      this.selection ? 'Ville modifiée.' : 'Ville ajoutée.');
  }

  async supprimer() {
    const v = this.selection;
    if (v) await this.valider(() => this.api.supprimer(v.id), 'Ville « ' + v.nom + ' » supprimée.');
  }

  private async valider(requete: () => Observable<unknown>, message: string) {
    if (!this.gestion || this.sauvegarde()) return;
    this.sauvegarde.set(true);
    this.erreurForm.set('');
    try {
      await this.lire(requete());
      this.dialogue().nativeElement.close();
      this.succes.set(message);
      await this.actualiser();
    } catch (e) {
      this.erreurForm.set(messageErreur(e));
    } finally {
      this.sauvegarde.set(false);
    }
  }
}
