import { Component, computed, input, signal } from '@angular/core';
import { JourTemperature } from '../../../core/rapport/rapport.service';
import { dateCourte, dateLongue, nombre } from '../../prevision/outils';

// Courbe des températures mesurées : bande du minimum au maximum, et ligne de la moyenne
@Component({
  selector: 'app-courbe-temperatures',
  templateUrl: './temperatures.html',
  styleUrl: './temperatures.css'
})
export class CourbeTemperatures {
  jours = input.required<JourTemperature[]>();
  choisi = signal<number | undefined>(undefined);

  dateCourte = dateCourte;
  dateLongue = dateLongue;
  nombre = nombre;

  // Graduations rondes, tous les 2, 5 ou 10 °C
  graduations = computed(() => {
    const bas = Math.min(...this.jours().map(j => j.minimum));
    const haut = Math.max(...this.jours().map(j => j.maximum));
    const pas = [2, 5, 10, 20].find(p => (haut - bas) / p <= 5) ?? 50;
    const debut = Math.floor(bas / pas) * pas;
    const fin = Math.max(debut + pas, Math.ceil(haut / pas) * pas);
    return Array.from({ length: Math.round((fin - debut) / pas) + 1 }, (_, i) => debut + i * pas);
  });

  points = computed(() => {
    const jours = this.jours();
    const temps = jours.map(j => new Date(j.jour + 'T00:00:00').getTime());
    const etendue = temps[temps.length - 1] - temps[0];
    return jours.map((jour, i) => ({
      jour,
      // Position en pourcentage, selon la vraie date : un jour sans relevé laisse un espace
      x: etendue === 0 ? 50 : (temps[i] - temps[0]) / etendue * 100,
      minimum: this.y(jour.minimum),
      maximum: this.y(jour.maximum),
      moyenne: this.y(jour.moyenne)
    }));
  });

  ligne = computed(() => this.tracer(this.points().map(p => [p.x, p.moyenne])));

  bande = computed(() => {
    const aller = this.tracer(this.points().map(p => [p.x, p.maximum]));
    const retour = this.tracer([...this.points()].reverse().map(p => [p.x, p.minimum]));
    return `${aller} ${retour.replace('M', 'L')} Z`;
  });

  selection = computed(() => {
    const i = this.choisi();
    return i === undefined ? undefined : this.points()[i];
  });

  y(temperature: number) {
    const g = this.graduations();
    return (g[g.length - 1] - temperature) / (g[g.length - 1] - g[0]) * 100;
  }

  // Choisit le jour le plus proche de la souris
  survoler(evenement: MouseEvent) {
    const zone = (evenement.currentTarget as HTMLElement).getBoundingClientRect();
    const x = (evenement.clientX - zone.left) / zone.width * 100;
    let proche = 0;
    this.points().forEach((p, i) => {
      if (Math.abs(p.x - x) < Math.abs(this.points()[proche].x - x)) {
        proche = i;
      }
    });
    this.choisi.set(proche);
  }

  // Au clavier : flèches gauche et droite
  deplacer(pas: number) {
    const i = this.choisi() ?? (pas > 0 ? -1 : this.jours().length);
    this.choisi.set(Math.min(this.jours().length - 1, Math.max(0, i + pas)));
  }

  private tracer(points: number[][]) {
    return points.map(([x, y], i) => `${i === 0 ? 'M' : 'L'}${x} ${y}`).join(' ');
  }
}
