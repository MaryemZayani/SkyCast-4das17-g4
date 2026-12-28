import { Component, signal } from '@angular/core';
import { keycloak } from '../../../core/auth/keycloak';

function champ(cle: string): string {
  const valeur = keycloak.tokenParsed?.[cle];
  return typeof valeur === 'string' ? valeur.trim() : '';
}

@Component({
  selector: 'app-profil',
  templateUrl: './profil.html',
  styleUrl: './profil.css'
})
export class Profil {
  readonly prenom = champ('given_name');
  readonly nom = champ('family_name');
  readonly utilisateur = champ('preferred_username');
  readonly nomComplet = [this.prenom, this.nom].filter(Boolean).join(' ') || this.utilisateur;
  readonly initiales = (this.prenom && this.nom
    ? this.prenom[0] + this.nom[0]
    : this.utilisateur[0] || this.nomComplet[0] || '').toUpperCase();
  readonly role = keycloak.tokenParsed?.realm_access?.roles?.some(r => r.toLowerCase() === 'admin')
    ? 'Administrateur' : 'Utilisateur';
  readonly coordonnees = [
    { libelle: 'Prénom', valeur: this.prenom },
    { libelle: 'Nom', valeur: this.nom },
    { libelle: "Nom d'utilisateur", valeur: this.utilisateur },
    { libelle: 'Email', valeur: champ('email') },
    { libelle: 'Rôle', valeur: this.role }
  ];
  readonly erreur = signal(false);
  readonly enCours = signal(false);

  async modifier() {
    this.erreur.set(false);
    this.enCours.set(true);
    try {
      // Vérifier la disponibilité avant de quitter SkyCast.
      const url = `${keycloak.authServerUrl}/realms/${keycloak.realm}/.well-known/openid-configuration`;
      const reponse = await fetch(url, { cache: 'no-store', signal: AbortSignal.timeout(5000) });
      if (!reponse.ok) throw new Error();
      await keycloak.accountManagement();
    } catch {
      this.erreur.set(true);
    } finally {
      this.enCours.set(false);
    }
  }
}
