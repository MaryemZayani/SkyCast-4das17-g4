import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface Filtres {
  villeId: string;
  stationId: number | null;
  debut: string;
  fin: string;
}

export interface Resume {
  nombreMesures: number;
  minimum: number | null;
  maximum: number | null;
  moyenne: number | null;
}

export interface JourTemperature {
  jour: string;
  nombreMesures: number;
  minimum: number;
  maximum: number;
  moyenne: number;
}

export interface JourPrecision {
  jour: string;
  ville: string;
  prevuMin: number;
  prevuMax: number;
  mesure: number;
  nombreMesures: number;
  ecart: number;
  dansIntervalle: boolean;
}

export type ParNiveau = Record<'VERT' | 'JAUNE' | 'ORANGE' | 'ROUGE', number>;

export interface ActiviteStation {
  stationId: number;
  station: string;
  ville: string;
  etat: string;
  nombreReleves: number;
  joursActifs: number;
  tauxActivite: number;
  dernierReleve: string | null;
  silencieuse: boolean;
}

export interface TableauDeBord {
  avertissements: string[];
  temperatures: { global: Resume; parJour: JourTemperature[] };
  precision: {
    global: {
      nombreComparaisons: number;
      ecartMoyen: number | null;
      biais: number | null;
      tauxDansIntervalle: number | null;
    };
    detail: JourPrecision[];
  };
  alertes: {
    global: { total: number; actives: number; rouges: number };
    parType: { type: string; total: number; parNiveau: ParNiveau }[];
  };
  stations: {
    global: { total: number; silencieuses: number; nombreReleves: number };
    detail: ActiviteStation[];
  };
}

export interface Rapport {
  id: number;
  titre: string;
  ville: string;
  stationId: number | null;
  station: string;
  debut: string;
  fin: string;
  creePar: string;
  creeLe: string;
}

export interface Ville {
  id: string;
  nom: string;
}

export interface Station {
  id: number;
  nom: string;
  villeId: string;
}

@Injectable({ providedIn: 'root' })
export class RapportService {
  private http = inject(HttpClient);
  private url = '/api/rapports';

  // ----- Listes pour les filtres -----
  getVilles() {
    return this.http.get<Ville[]>('/api/villes');
  }

  getStations() {
    return this.http.get<Station[]>('/api/stations');
  }

  // ----- Statistiques -----
  getTableauDeBord(filtres: Filtres) {
    return this.http.get<TableauDeBord>('/api/statistiques/tableau-de-bord', {
      params: this.sansVide(filtres)
    });
  }

  // ----- Rapports -----
  getAll() {
    return this.http.get<Rapport[]>(this.url);
  }

  creer(titre: string, filtres: Filtres) {
    return this.http.post<Rapport>(this.url, { titre, ...this.sansVide(filtres) });
  }

  supprimer(id: number) {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  // Le token est nécessaire : on lit le fichier avec HttpClient, pas avec un simple lien
  telecharger(id: number, format: 'pdf' | 'excel') {
    return this.http.get(`${this.url}/${id}/${format}`, { responseType: 'blob' });
  }

  private sansVide(filtres: Filtres) {
    const resultat: Record<string, string> = { debut: filtres.debut, fin: filtres.fin };
    if (filtres.villeId) {
      resultat['villeId'] = filtres.villeId;
    }
    if (filtres.stationId !== null) {
      resultat['stationId'] = String(filtres.stationId);
    }
    return resultat;
  }
}
