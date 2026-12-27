import { HttpErrorResponse } from '@angular/common/http';
import { Station } from '../../core/releve/releve.service';
import { dateCourte, nombre } from '../prevision/outils';

export function nomStation(stations: Station[], id: number) {
  return stations.find(station => station.id === id)?.nom ?? `Station n° ${id}`;
}

// 12.5 et "°C" deviennent "12,5 °C". Une mesure absente devient "–"
export function mesure(valeur: number | null, unite: string) {
  return valeur === null ? '–' : `${nombre(valeur)} ${unite}`;
}

// "2026-12-26T12:00:00" devient "26/12/2026 à 12:00"
export function dateHeure(date: string | null) {
  return date === null ? '–' : `${dateCourte(date.slice(0, 10))} à ${date.slice(11, 16)}`;
}

// 90 devient "Est"
export function direction(degres: number | null) {
  if (degres === null) {
    return '–';
  }
  const noms = ['Nord', 'Nord-est', 'Est', 'Sud-est', 'Sud', 'Sud-ouest', 'Ouest', 'Nord-ouest'];
  return noms[Math.round((degres % 360) / 45) % 8];
}

// Le back renvoie un code : on le traduit en message clair
export function messageErreur(erreur: HttpErrorResponse, introuvable = 'Élément introuvable.') {
  switch (erreur.status) {
    case 400: return 'Les données envoyées ne sont pas valides.';
    case 401: return 'Connexion nécessaire : votre session a peut-être expiré.';
    case 403: return "Votre compte n'a pas le droit de faire cette action.";
    case 404: return introuvable;
    case 503: return 'Relevé ou Station est indisponible. Réessayez dans un instant.';
    default: return 'Le serveur ne répond pas. Vérifiez que Relevé est lancé.';
  }
}
