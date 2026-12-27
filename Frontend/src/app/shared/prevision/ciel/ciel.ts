import { Component, input } from '@angular/core';

// Le décor animé : il change selon la condition météo, sans aucune donnée à charger
@Component({
  selector: 'app-ciel',
  templateUrl: './ciel.html',
  styleUrl: './ciel.css'
})
export class Ciel {
  condition = input('');

  fonds = ['ENSOLEILLE', 'NUAGEUX', 'PLUVIEUX', 'ORAGEUX', 'NEIGEUX', 'VENTEUX'];

  // Gouttes et flocons : position, retard et durée différents pour un rendu naturel
  gouttes = Array.from({ length: 46 }, (_, i) => ({
    id: i,
    gauche: (i * 37) % 100,
    retard: -((i * 53) % 100) / 60,
    duree: 0.75 + ((i * 17) % 10) / 22
  }));

  flocons = Array.from({ length: 34 }, (_, i) => ({
    id: i,
    gauche: (i * 41) % 100,
    retard: -((i * 29) % 100) / 9,
    duree: 8 + ((i * 13) % 10) / 1.6,
    taille: 4 + (i * 7) % 6
  }));

  est(...conditions: string[]) {
    return conditions.includes(this.condition());
  }
}
