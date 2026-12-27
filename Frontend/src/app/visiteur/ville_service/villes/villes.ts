import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { forkJoin, timeout } from 'rxjs';
import { NiveauAlerte, Region, Ville, VilleService, niveaux, normaliser, numerosPages } from '../../../core/ville/ville.service';

@Component({
  selector: 'app-villes',
  imports: [FormsModule],
  templateUrl: './villes.html',
  styleUrl: './villes.css'
})
export class VillesPage {
  private api = inject(VilleService);
  niveaux = niveaux;
  codes = Object.keys(niveaux) as NiveauAlerte[];

  // undefined = chargement, null = erreur
  villes = signal<Ville[] | null | undefined>(undefined);
  regions: Region[] = [];
  nomRegion = new Map<string, string>();
  recherche = '';
  region = '';
  page = 1;
  readonly taille = 8;   // 8 villes par page (2 lignes de 4 cartes)
  numerosPages = numerosPages;

  constructor() {
    // Lecture publique : aucun token envoyé (GET ouverts par la gateway)
    forkJoin([this.api.villes(true), this.api.regions(true)]).pipe(timeout(12000)).subscribe({
      next: ([villes, regions]) => {
        this.regions = regions.sort((a, b) => a.nom.localeCompare(b.nom, 'fr'));
        this.nomRegion = new Map(regions.map(r => [r.id, r.nom]));
        this.villes.set(villes.sort((a, b) => a.nom.localeCompare(b.nom, 'fr')));
      },
      error: () => this.villes.set(null)
    });
  }

  niveau(v: Ville): NiveauAlerte { return v.niveauAlerte ?? 'VERT'; }

  // Nombre de villes pour un niveau d'alerte (affiché dans la légende)
  nombre(n: NiveauAlerte) { return (this.villes() ?? []).filter(v => this.niveau(v) === n).length; }

  filtrer(liste: Ville[]) {
    const q = normaliser(this.recherche);
    return liste.filter(v => (!this.region || v.regionId === this.region)
      && normaliser(v.nom + ' ' + v.codePostal).includes(q));
  }
}
