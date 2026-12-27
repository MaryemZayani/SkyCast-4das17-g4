import { Component, ElementRef, OnInit, inject, input, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable, firstValueFrom, timeout } from 'rxjs';
import { Pays, VilleService, messageErreur, normaliser } from '../../../core/ville/ville.service';

// Onglet « Pays » de /admin/villes
@Component({
  selector: 'app-pays',
  imports: [FormsModule],
  templateUrl: './pays.html',
  styleUrl: '../villes/villes.css'
})
export class PaysOnglet implements OnInit {
  private api = inject(VilleService);
  private dialogue = viewChild.required<ElementRef<HTMLDialogElement>>('dialogue');
  readonly gestion = input(false);   // true seulement pour un admin connecté

  lignes = signal<Pays[]>([]);
  nbRegions = new Map<string, number>();
  chargement = signal(false);
  sauvegarde = signal(false);
  erreur = signal('');
  succes = signal('');
  erreurForm = signal('');
  recherche = '';

  action: 'edition' | 'suppression' = 'edition';
  selection?: Pays;
  saisie = { nom: '', codeISO: '' };

  ngOnInit() { this.actualiser(); }

  private lire<T>(requete: Observable<T>) { return firstValueFrom(requete.pipe(timeout(15000))); }

  async actualiser() {
    this.chargement.set(true);
    this.erreur.set('');
    try {
      const [pays, regions] = await Promise.all([this.lire(this.api.pays()), this.lire(this.api.regions())]);
      this.nbRegions = new Map();
      regions.forEach(r => this.nbRegions.set(r.paysId, (this.nbRegions.get(r.paysId) ?? 0) + 1));
      this.lignes.set(pays.sort((a, b) => a.nom.localeCompare(b.nom, 'fr')));
    } catch (e) {
      this.erreur.set(messageErreur(e));
    } finally {
      this.chargement.set(false);
    }
  }

  get resultats() {
    const q = normaliser(this.recherche);
    return this.lignes().filter(p => normaliser(p.nom + ' ' + p.codeISO).includes(q));
  }

  editer(p?: Pays) {
    this.saisie = p ? { nom: p.nom, codeISO: p.codeISO } : { nom: '', codeISO: '' };
    this.ouvrir('edition', p);
  }

  ouvrir(action: typeof this.action, p?: Pays) {
    if (!this.gestion()) return;
    this.action = action;
    this.selection = p;
    this.erreurForm.set('');
    this.succes.set('');
    this.dialogue().nativeElement.showModal();
  }

  enregistrer() {
    const s = { nom: this.saisie.nom.trim(), codeISO: this.saisie.codeISO.trim().toUpperCase() };
    this.valider(() => this.api.enregistrerPays(s, this.selection?.id),
      this.selection ? 'Pays modifié.' : 'Pays ajouté.');
  }

  supprimer() {
    const p = this.selection;
    if (p) this.valider(() => this.api.supprimerPays(p.id), 'Pays « ' + p.nom + ' » supprimé.');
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
