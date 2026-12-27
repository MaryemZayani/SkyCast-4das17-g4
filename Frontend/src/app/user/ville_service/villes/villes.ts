import { Component, ElementRef, OnInit, inject, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { firstValueFrom, timeout } from 'rxjs';
import {
  NiveauAlerte, Pays, Region, Ville, VilleService,
  gravite, messageErreur, niveaux, normaliser, numerosPages
} from '../../../core/ville/ville.service';
import { FicheVille } from '../../../admin/ville_service/fiche/fiche';

// Espace utilisateur : consultation des villes en cartes (lecture seule)
@Component({
  selector: 'app-user-villes',
  imports: [FormsModule, FicheVille],
  templateUrl: './villes.html',
  styleUrls: ['../../../admin/ville_service/villes/villes.css', './villes.css']
})
export class VillesPage implements OnInit {
  private api = inject(VilleService);
  private dialogue = viewChild.required<ElementRef<HTMLDialogElement>>('dialogue');

  niveaux = niveaux;
  codesNiveau = Object.keys(niveaux) as NiveauAlerte[];
  numerosPages = numerosPages;

  lignes = signal<Ville[]>([]);
  regions: Region[] = [];
  pays: Pays[] = [];
  nomRegion = new Map<string, string>();
  nomPays = new Map<string, string>();
  paysDeRegion = new Map<string, string>();
  chargement = signal(false);
  erreur = signal('');

  recherche = '';
  filtrePays = '';
  filtreRegion = '';
  filtreNiveau = '';
  page = 1;
  readonly taille = 8;
  selection?: Ville;

  ngOnInit() { this.actualiser(); }

  async actualiser() {
    this.chargement.set(true);
    this.erreur.set('');
    try {
      const [villes, regions, pays] = await Promise.all([
        firstValueFrom(this.api.villes().pipe(timeout(15000))),
        firstValueFrom(this.api.regions().pipe(timeout(15000))),
        firstValueFrom(this.api.pays().pipe(timeout(15000)))
      ]);
      this.pays = pays.sort((a, b) => a.nom.localeCompare(b.nom, 'fr'));
      this.regions = regions.sort((a, b) => a.nom.localeCompare(b.nom, 'fr'));
      this.nomRegion = new Map(regions.map(r => [r.id, r.nom]));
      this.nomPays = new Map(pays.map(p => [p.id, p.nom]));
      this.paysDeRegion = new Map(regions.map(r => [r.id, r.paysId]));
      // Les villes en alerte d'abord (rouge, orange, jaune), puis par nom
      this.lignes.set(villes.sort((a, b) =>
        gravite[this.niveau(b)] - gravite[this.niveau(a)] || a.nom.localeCompare(b.nom, 'fr')));
    } catch (e) {
      this.erreur.set(messageErreur(e));
    } finally {
      this.chargement.set(false);
    }
  }

  paysDe(v: Ville) { return this.nomPays.get(this.paysDeRegion.get(v.regionId) ?? '') ?? ''; }

  niveau(v: Ville): NiveauAlerte { return v.niveauAlerte ?? 'VERT'; }

  get regionsFiltre() {
    return this.filtrePays ? this.regions.filter(r => r.paysId === this.filtrePays) : this.regions;
  }

  get resultats() {
    const q = normaliser(this.recherche);
    return this.lignes().filter(v =>
      (!this.filtrePays || this.paysDeRegion.get(v.regionId) === this.filtrePays)
      && (!this.filtreRegion || v.regionId === this.filtreRegion)
      && (!this.filtreNiveau || this.niveau(v) === this.filtreNiveau)
      && normaliser([v.nom, v.codePostal, this.nomRegion.get(v.regionId) ?? ''].join(' ')).includes(q));
  }

  get enAlerte() { return this.lignes().filter(v => this.niveau(v) !== 'VERT').length; }
  get pourcentAlerte() { return this.lignes().length ? Math.round(this.enAlerte * 100 / this.lignes().length) : 0; }
  get habitants() { return this.lignes().reduce((total, v) => total + (v.population ?? 0), 0); }
  get villesEquipees() { return this.lignes().filter(v => (v.nbStationsActives ?? 0) > 0).length; }
  get stationsActives() { return this.lignes().reduce((total, v) => total + (v.nbStationsActives ?? 0), 0); }

  effacer() { this.recherche = this.filtrePays = this.filtreRegion = this.filtreNiveau = ''; this.page = 1; }

  details(v: Ville) {
    this.selection = v;
    this.dialogue().nativeElement.showModal();
  }
}
