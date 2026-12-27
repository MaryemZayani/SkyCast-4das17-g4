import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { keycloak } from '../auth/keycloak';

export interface Alerte { id?: string; type: string; niveau: string; statut: string; message: string; villeId: string; stationId?: number; dateDebut?: string; dateFin?: string; }
export interface Regle { id?: string; type: string; parametre: string; operateur: string; seuil: number; niveauAlerte: string; actif: boolean; }
export interface Abonnement { id?: string; utilisateurId: number; villeId: string; type: string; actif: boolean; }
export interface Notif { id: string; canal: string; dateEnvoi: string; alerteId: string; }

export const TYPES = ['CANICULE', 'FROID', 'TEMPETE', 'PLUIE_FORTE', 'INONDATION'];
export const NIVEAUX = ['VERT', 'JAUNE', 'ORANGE', 'ROUGE'];

export function erreur(e: any): string {
  if (e.status === 403) return 'Accès refusé : ce compte n’a pas le rôle nécessaire.';
  if (e.status === 503) return 'Un service nécessaire est indisponible (ville-service ?).';
  return e.error?.message ?? 'Erreur : vérifiez qu’alerte-service et Keycloak sont démarrés.';
}

@Injectable({ providedIn: 'root' })
export class AlerteService {
  private http = inject(HttpClient);

  // Le token est ajouté par tokenInterceptor (core/auth/keycloak.ts)
  actives() { return this.http.get<Alerte[]>('/api/alertes/actives'); }

  call<T>(method: string, url: string, body?: unknown) {
    return this.http.request<T>(method, '/api/' + url, { body });
  }

  logout() { keycloak.logout({ redirectUri: window.location.origin + '/alertes' }); }
}
