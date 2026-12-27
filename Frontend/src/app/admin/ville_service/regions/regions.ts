import { Component, ElementRef, OnInit, inject, input, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable, firstValueFrom, timeout } from 'rxjs';
import { Pays, Region, VilleService, messageErreur, normaliser } from '../../../core/ville/ville.service';

// Onglet « Régions » de /admin/villes
@Component({
  selector: 'app-regions',
  imports: [FormsModule],
  templateUrl: './regions.html',
  styleUrl: '../villes/villes.css'
})
export class RegionsOnglet implements OnInit {
  private api = inject(VilleService);
  private dialogue = viewChild.required<ElementRef<HTMLDialogElement>>('dialogue');
  readonly gestion = input(false);   // true seulement pour un admin connecté

  lignes = signal<Region[]>([]);
  pays: Pays[] = [];
  nomPays = new Map<string, string>();
  nbVilles = new Map<string, number>();
  chargement = signal(false);
  sauvegarde = signal(false);
  erreur = signal('');
  succes = signal('');
  erreurForm = signal('');
  recherche = '';
  filtrePays = '';

  action: 'edition' | 'suppression' = 'edition';
  selection?: Region;
  saisie = { nom: '', codeRegion: '', paysId: '' };

  ngOnInit() { this.actualiser(); }

  private lire<T>(requete: Observable<T>) { return firstValueFrom(requete.pipe(timeout(15000))); }

  async actualiser() {
    this.chargement.set(true);
    this.erreur.set('');
    try {
      const [regions, pays, villes] = await Promise.all([
        this.lire(this.api.regions()), this.lire(this.api.pays()), this.lire(this.api.villes())]);
      this.pays = pays.sort((a, b) => a.nom.localeCompare(b.nom, 'fr'));
      this.nomPays = new Map(pays.map(p => [p.id, p.nom]));
      this.nbVilles = new Map();
      villes.forEach(v => this.nbVilles.set(v.regionId, (this.nbVilles.get(v.regionId) ?? 0) + 1));
      this.lignes.set(regions.sort((a, b) => a.nom.localeCompare(b.nom, 'fr')));
    } catch (e) {
      this.erreur.set(messageErreur(e));
    } finally {
      this.chargement.set(false);
    }
  }

  get resultats() {
    const q = normaliser(this.recherche);
    return this.lignes().filter(r => (!this.filtrePays || r.paysId === this.filtrePays)
      && normaliser(r.nom + ' ' + r.codeRegion).includes(q));
  }

  editer(r?: Region) {
    if (!this.gestion()) return;
    this.saisie = r ? { nom: r.nom, codeRegion: r.codeRegion, paysId: r.paysId }
      : { nom: '', codeRegion: '', paysId: this.filtrePays || (this.pays.length === 1 ? this.pays[0].id : '') };
    this.ouvrir('edition', r);
  }

  ouvrir(action: typeof this.action, r?: Region) {
    if (!this.gestion()) return;
    this.action = action;
    this.selection = r;
    this.erreurForm.set('');
    this.succes.set('');
    this.dialogue().nativeElement.showModal();
  }

  enregistrer() {
    const s = { nom: this.saisie.nom.trim(), codeRegion: this.saisie.codeRegion.trim().toUpperCase(), paysId: this.saisie.paysId };
    this.valider(() => this.api.enregistrerRegion(s, this.selection?.id),
      this.selection ? 'Région modifiée.' : 'Région ajoutée.');
  }

  supprimer() {
    const r = this.selection;
    if (r) this.valider(() => this.api.supprimerRegion(r.id), 'Région « ' + r.nom + ' » supprimée.');
  }

  private async valider(requete: () => Observable<unknown>, message: string) {
    if (!this.gestion() || this.sauvegarde()) return;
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
