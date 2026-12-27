import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface ResumeJournalier {
  id: number;
  stationId: number;
  jour: string;
  tempMin: number | null;
  tempMax: number | null;
  tempMoyenne: number | null;
  humiditeMoyenne: number | null;
}

export interface Releve {
  id?: number;
  dateReleve: string | null;
  temperature: number | null;
  humidite: number | null;
  vitesseVent: number | null;
  directionVent: number | null;
  pression: number | null;
  stationId: number;
  resumeJournalier?: ResumeJournalier | null;
}

export interface Station {
  id: number;
  nom: string;
}

@Injectable({ providedIn: 'root' })
export class ReleveService {
  private http = inject(HttpClient);
  private url = '/api/releves';
  private urlResumes = '/api/resumes-journaliers';

  // ----- User et admin -----
  getAll() {
    return this.http.get<Releve[]>(this.url);
  }

  getResumes() {
    return this.http.get<ResumeJournalier[]>(this.urlResumes);
  }

  // Sert à afficher le nom des stations à la place de leur numéro
  getStations() {
    return this.http.get<Station[]>('/api/stations');
  }

  // ----- Admin -----
  ajouter(releve: Releve) {
    return this.http.post<Releve>(this.url, releve);
  }

  modifier(id: number, releve: Releve) {
    return this.http.put<Releve>(`${this.url}/${id}`, releve);
  }

  supprimer(id: number) {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  calculerResume(stationId: number, jour: string) {
    return this.http.post<ResumeJournalier>(`${this.urlResumes}/calculer`, null, {
      params: { stationId, jour }
    });
  }

  supprimerResume(id: number) {
    return this.http.delete<void>(`${this.urlResumes}/${id}`);
  }
}
