import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface Prevision {
  id?: number;
  datePrevision: string;
  temperatureMin: number;
  temperatureMax: number;
  condition: string;
  probabilitePluie: number;
  vitesseVent: number;
  villeId: string;
}

export interface Comparaison {
  id: number;
  temperatureMesure: number;
  ecart: number;
  dateComparaison: string;
  prevision: Prevision;
}

@Injectable({ providedIn: 'root' })
export class PrevisionService {
  private http = inject(HttpClient);
  private url = '/api/previsions';
  private urlComparaisons = '/api/comparaisons';

  // ----- Visiteur (public) -----
  getSeptJours(villeId: string) {
    return this.http.get<Prevision[]>(`${this.url}/ville/${villeId}/7jours`);
  }

  // ----- User et admin -----
  getAll() {
    return this.http.get<Prevision[]>(this.url);
  }

  getComparaisons() {
    return this.http.get<Comparaison[]>(this.urlComparaisons);
  }

  // ----- Admin -----
  ajouter(prevision: Prevision) {
    return this.http.post<Prevision>(this.url, prevision);
  }

  modifier(id: number, prevision: Prevision) {
    return this.http.put<Prevision>(`${this.url}/${id}`, prevision);
  }

  supprimer(id: number) {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  comparer(previsionId: number, stationId: number) {
    return this.http.post<Comparaison>(this.urlComparaisons, { previsionId, stationId });
  }

  supprimerComparaison(id: number) {
    return this.http.delete<void>(`${this.urlComparaisons}/${id}`);
  }
}
