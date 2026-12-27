import { Directive, OnInit, signal, inject, viewChild, ElementRef, DestroyRef } from '@angular/core';
import { Observable, firstValueFrom, timeout } from 'rxjs';
import { keycloak } from '../../core/auth/keycloak';
import { StationApi, messageErreur } from './station-api';

@Directive()
export abstract class Gestion<T extends { id: number }> implements OnInit {
  protected api = inject(StationApi);
  private destroy = inject(DestroyRef);
  private dialogue = viewChild.required<ElementRef<HTMLDialogElement>>('dialogue');
  abstract readonly admin: boolean;
  abstract readonly collection: 'stations' | 'capteurs';
  abstract charger(): Promise<void>;
  autorise = false;
  connexion = !keycloak.authenticated;
  erreur = signal('');
  avertissement = signal('');
  succes = signal('');
  chargement = signal(false);
  sauvegarde = signal(false);
  erreurForm = signal('');
  lignes = signal<T[]>([]);
  recherche = '';
  filtre = '';
  page = 1;
  taille = 8;
  selection?: T;
  action: 'edition' | 'suppression' | 'detail' = 'detail';

  ngOnInit() {
    if (this.connexion) { this.connecter(); return; }
    this.autorise = keycloak.hasResourceRole('admin', 'station-service') ||
      (!this.admin && keycloak.hasResourceRole('user', 'station-service'));
    if (this.autorise) this.actualiser();
    else this.erreur.set('Accès réservé aux ' + (this.admin ? 'administrateurs.' : 'utilisateurs du service Stations.'));
  }

  connecter() {
    keycloak.login({ redirectUri: location.href }).catch(() =>
      this.erreur.set('Connexion à Keycloak impossible. Réessayez.'));
  }

  lire<R>(requete: Observable<R>) {
    return firstValueFrom(requete.pipe(timeout(20000)));
  }

  async actualiser() {
    if (!this.autorise || this.chargement()) return;
    this.chargement.set(true);
    this.erreur.set('');
    this.avertissement.set('');
    try { await this.charger(); }
    catch (e) { this.erreur.set(messageErreur(e)); }
    finally { this.chargement.set(false); }
  }

  ouvrir(action: typeof this.action, ligne?: T) {
    if (!this.autorise || (!this.admin && action !== 'detail')) return;
    this.selection = ligne;
    this.action = action;
    this.erreurForm.set('');
    this.succes.set('');
    this.dialogue().nativeElement.showModal();
  }

  async valider(requete: Observable<unknown>, message: string) {
    if (!this.admin || !this.autorise || this.sauvegarde()) return;
    this.sauvegarde.set(true);
    this.erreurForm.set('');
    try {
      await this.lire(requete);
      if (this.destroy.destroyed) return;
      this.dialogue().nativeElement.close();
      this.succes.set(message);
      this.page = 1;
      await this.actualiser();
    } catch (e) { this.erreurForm.set(messageErreur(e)); }
    finally { this.sauvegarde.set(false); }
  }

  supprimer() {
    if (this.selection && this.action === 'suppression') {
      this.valider(this.api.supprimer(this.collection, this.selection.id), 'Suppression effectuée.');
    }
  }
}