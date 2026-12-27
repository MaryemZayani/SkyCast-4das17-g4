import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';

export const etats = { ACTIVE: 'Active', INACTIVE: 'Inactive', MAINTENANCE: 'En maintenance' };
export const types = {
  TEMPERATURE: ['Température', '°C', 'temp'],
  HUMIDITE: ['Humidité', '%', 'drop'],
  VENT: ['Vent', 'km/h', 'wind'],
  PRESSION: ['Pression', 'hPa', 'chart']
};
export interface Ville { id: string; nom: string; codePostal: string }
export interface Station {
  id: number;
  nom: string;
  villeId: string;
  latitude: number;
  longitude: number;
  altitude: number | null;
  etat: keyof typeof etats;
}
export interface Capteur {
  id: number;
  type: keyof typeof types;
  unite: string;
  actif: boolean;
  stationId: number;
}

@Injectable({ providedIn: 'root' })
export class StationApi {
  private http = inject(HttpClient);
  villes() { return this.http.get<Ville[]>('/api/villes'); }
  stations(villeId = '') {
    return this.http.get<Station[]>('/api/stations', villeId ? { params: { villeId } } : {});
  }
  capteurs() { return this.http.get<Capteur[]>('/api/capteurs'); }
  enregistrerStation(data: Omit<Station, 'id'>, id?: number) {
    return id == null ? this.http.post<Station>('/api/stations', data)
      : this.http.put<Station>('/api/stations/' + id, data);
  }
  enregistrerCapteur(data: Omit<Capteur, 'id'>, id?: number) {
    return id == null ? this.http.post<Capteur>('/api/capteurs', data)
      : this.http.put<Capteur>('/api/capteurs/' + id, data);
  }
  supprimer(collection: 'stations' | 'capteurs', id: number) {
    return this.http.delete<void>('/api/' + collection + '/' + id);
  }
}

export function messageErreur(e: unknown): string {
  if (e instanceof HttpErrorResponse) {
    switch (e.status) {
      case 401: return 'Session expirée. Reconnectez-vous pour continuer.';
      case 403: return 'Votre compte ne dispose pas des droits nécessaires.';
      case 404: return 'Ressource introuvable. Actualisez la liste.';
      case 409: return 'Conflit avec des données existantes. Vérifiez les éléments associés.';
      case 400: return 'Données refusées. Vérifiez les champs et les identifiants associés.';
    }
  }
  return 'Service indisponible. Vérifiez la connexion puis réessayez.';
}

export function normaliser(texte: string) {
  return texte.trim().toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '');
}