import { HttpErrorResponse } from '@angular/common/http';

export interface Ville {
  id: string;
  nom: string;
}

// Les 6 conditions de l'enum ConditionMeteo du back
export const CONDITIONS = [
  { code: 'ENSOLEILLE', texte: 'Ensoleillé', image: '/sun.svg' },
  { code: 'NUAGEUX', texte: 'Nuageux', image: '/overcast.svg' },
  { code: 'PLUVIEUX', texte: 'Pluvieux', image: '/showers.svg' },
  { code: 'ORAGEUX', texte: 'Orageux', image: '/orage.svg' },
  { code: 'NEIGEUX', texte: 'Neigeux', image: '/neige.svg' },
  { code: 'VENTEUX', texte: 'Venteux', image: '/vent.svg' }
];

export function condition(code: string) {
  return CONDITIONS.find(c => c.code === code) ?? CONDITIONS[1];
}

export function nomVille(villes: Ville[], id: string) {
  return villes.find(ville => ville.id === id)?.nom ?? 'Ville inconnue';
}

// Date du jour + un nombre de jours, au format du back : "2026-12-26"
export function dateDuJour(plus = 0) {
  const d = new Date();
  d.setDate(d.getDate() + plus);
  const mois = String(d.getMonth() + 1).padStart(2, '0');
  const jour = String(d.getDate()).padStart(2, '0');
  return `${d.getFullYear()}-${mois}-${jour}`;
}

// "2026-12-26" devient "samedi 26 décembre"
export function dateLongue(date: string) {
  return new Date(date + 'T00:00:00').toLocaleDateString('fr-FR', {
    weekday: 'long', day: 'numeric', month: 'long'
  });
}

// "2026-12-26" devient "26/12/2026"
export function dateCourte(date: string) {
  return date.split('-').reverse().join('/');
}

// 12.5 devient "12,5"
export function nombre(valeur: number) {
  return valeur.toLocaleString('fr-FR', { maximumFractionDigits: 1 });
}

// Affiche le message envoyé par le back, sinon un message clair
export function messageErreur(erreur: HttpErrorResponse) {
  if (erreur.error?.message) {
    return erreur.error.message as string;
  }
  switch (erreur.status) {
    case 401: return 'Connexion nécessaire : votre session a peut-être expiré.';
    case 403: return "Votre compte n'a pas le droit de faire cette action.";
    default: return 'Le serveur ne répond pas. Vérifiez que la Gateway et Prévision sont lancées.';
  }
}
