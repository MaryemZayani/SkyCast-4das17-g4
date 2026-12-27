import { Injectable, inject } from '@angular/core';
import { HttpBackend, HttpClient, HttpErrorResponse } from '@angular/common/http';

// Données renvoyées par ville-service (voir VilleDTO, RegionDTO et PaysDTO)
export type NiveauAlerte = 'VERT' | 'JAUNE' | 'ORANGE' | 'ROUGE';

export interface Pays { id: string; nom: string; codeISO: string }
export interface Region { id: string; nom: string; codeRegion: string; paysId: string }
export interface Ville {
  id: string;
  nom: string;
  codePostal: string;
  latitude: number;
  longitude: number;
  fuseauHoraire: string;
  population: number;
  regionId: string;
  niveauAlerte?: NiveauAlerte | null;    // rempli par ville-service (Alerte)
  nbStationsActives?: number | null;     // rempli par ville-service (Station)
}
// Champs envoyés pour un ajout ou une modification
export type VilleSaisie = Omit<Ville, 'id' | 'niveauAlerte' | 'nbStationsActives'>;

// Libellé et couleur de chaque niveau d'alerte
export const niveaux: Record<NiveauAlerte, { libelle: string; couleur: string }> = {
  VERT: { libelle: 'Aucune alerte', couleur: '#16bd65' },
  JAUNE: { libelle: 'Vigilance jaune', couleur: '#e0b000' },
  ORANGE: { libelle: 'Vigilance orange', couleur: '#ff8a00' },
  ROUGE: { libelle: 'Vigilance rouge', couleur: '#ff3857' }
};

@Injectable({ providedIn: 'root' })
export class VilleService {
  // Appels passant par l'intercepteur : le token est ajouté si l'utilisateur est connecté
  private http = inject(HttpClient);
  // Lecture publique sans token : un token expiré donnerait 401 même sur un GET ouvert
  private publicHttp = new HttpClient(inject(HttpBackend));

  // Lecture (ouverte à tous par la gateway)
  villes(publique = false) { return (publique ? this.publicHttp : this.http).get<Ville[]>('/api/villes'); }
  regions(publique = false) { return (publique ? this.publicHttp : this.http).get<Region[]>('/api/regions'); }
  pays(publique = false) { return (publique ? this.publicHttp : this.http).get<Pays[]>('/api/pays'); }

  // Ajout, modification, suppression (rôle admin)
  enregistrer(ville: VilleSaisie, id?: string) {
    return id ? this.http.put<Ville>('/api/villes/' + id, ville)
      : this.http.post<Ville>('/api/villes', ville);
  }
  supprimer(id: string) { return this.http.delete<void>('/api/villes/' + id); }

  // Régions et pays (onglets de /admin/villes, rôle admin)
  enregistrerRegion(region: Omit<Region, 'id'>, id?: string) {
    return id ? this.http.put<Region>('/api/regions/' + id, region)
      : this.http.post<Region>('/api/regions', region);
  }
  supprimerRegion(id: string) { return this.http.delete<void>('/api/regions/' + id); }

  enregistrerPays(pays: Omit<Pays, 'id'>, id?: string) {
    return id ? this.http.put<Pays>('/api/pays/' + id, pays)
      : this.http.post<Pays>('/api/pays', pays);
  }
  supprimerPays(id: string) { return this.http.delete<void>('/api/pays/' + id); }

  // Conservée telle quelle : utilisée par les pages Prévision (getAll<Ville>('/api/villes'))
  getAll<T>(url: string) {
    return this.http.get<T[]>(url);
  }
}

// Message lisible à partir de la réponse d'erreur de ville-service
export function messageErreur(e: unknown): string {
  if (e instanceof HttpErrorResponse) {
    const corps = e.error ?? {};
    if (e.status === 400 && corps.validationErrors) {
      return Object.values(corps.validationErrors).join(' ');
    }
    if ([400, 404, 409, 503].includes(e.status) && typeof corps.message === 'string') {
      return corps.message;
    }
    switch (e.status) {
      case 401: return 'Session expirée. Reconnectez-vous.';
      case 403: return 'Action réservée aux administrateurs.';
      case 404: return 'Élément introuvable. Actualisez la liste.';
      case 409: return 'Cette ville possède encore des stations.';
      case 503: return 'Service Station indisponible : la ville n’a pas été supprimée.';
    }
  }
  return 'Service Villes indisponible. Vérifiez que la gateway et ville-service sont lancés.';
}

// Ordre de gravité : sert à afficher les villes en alerte en premier
export const gravite: Record<NiveauAlerte, number> = { ROUGE: 3, ORANGE: 2, JAUNE: 1, VERT: 0 };

// Numéros de page à afficher pour la pagination (1, 2, 3...)
export function numerosPages(total: number, taille: number): number[] {
  return Array.from({ length: Math.ceil(total / taille) }, (_, i) => i + 1);
}

export function normaliser(texte: string) {
  return texte.trim().toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '');
}
