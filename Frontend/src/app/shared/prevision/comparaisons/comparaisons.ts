import { Component, computed, input, output, signal } from '@angular/core';
import { Comparaison } from '../../../core/prevision/prevision.service';
import { Ville, dateCourte, nombre, nomVille } from '../outils';

// Compare la température prévue avec celle mesurée par une station (Relevé)
@Component({
  selector: 'app-comparaisons-previsions',
  templateUrl: './comparaisons.html',
  styleUrls: ['../prevision.css', './comparaisons.css']
})
export class ComparaisonsPrevisions {
  comparaisons = input.required<Comparaison[]>();
  villes = input.required<Ville[]>();
  admin = input(false);
  supprimer = output<Comparaison>();

  aConfirmer = signal<number | undefined>(undefined);

  dateCourte = dateCourte;
  nombre = nombre;
  nomVille = nomVille;

  ecartMoyen = computed(() => {
    const liste = this.comparaisons();
    return liste.length === 0 ? 0 : liste.reduce((total, c) => total + c.ecart, 0) / liste.length;
  });

  // Même échelle pour toutes les lignes, avec 2 °C de marge
  debut = computed(() => Math.floor(Math.min(
    ...this.comparaisons().map(c => Math.min(c.prevision.temperatureMin, c.temperatureMesure)))) - 2);
  fin = computed(() => Math.ceil(Math.max(
    ...this.comparaisons().map(c => Math.max(c.prevision.temperatureMax, c.temperatureMesure)))) + 2);

  position(temperature: number) {
    return (temperature - this.debut()) / (this.fin() - this.debut()) * 100;
  }

  dansIntervalle(c: Comparaison) {
    return c.temperatureMesure >= c.prevision.temperatureMin
      && c.temperatureMesure <= c.prevision.temperatureMax;
  }

  confirmer(c: Comparaison) {
    this.aConfirmer.set(undefined);
    this.supprimer.emit(c);
  }
}
