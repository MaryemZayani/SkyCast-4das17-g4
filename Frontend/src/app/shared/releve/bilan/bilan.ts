import { Component, computed, input, output, signal } from '@angular/core';
import { Releve, ResumeJournalier, Station } from '../../../core/releve/releve.service';
import { dateCourte } from '../../prevision/outils';
import { mesure, nomStation } from '../outils';

// Chiffres clés des relevés + tableau des résumés journaliers
@Component({
  selector: 'app-bilan-releves',
  templateUrl: './bilan.html',
  styleUrls: ['../../prevision/prevision.css', '../releve.css', './bilan.css']
})
export class BilanReleves {
  releves = input.required<Releve[]>();
  resumes = input.required<ResumeJournalier[]>();
  stations = input.required<Station[]>();
  admin = input(false);

  recalculer = output<ResumeJournalier>();
  supprimer = output<ResumeJournalier>();

  stationChoisie = signal('');
  aConfirmer = signal<number | undefined>(undefined);

  dateCourte = dateCourte;
  mesure = mesure;
  nomStation = nomStation;

  numeros = computed(() => [...new Set([
    ...this.releves().map(r => r.stationId),
    ...this.resumes().map(r => r.stationId)
  ])].sort((a, b) => a - b));

  // Chiffres clés, calculés sur les relevés de la station choisie
  chiffres = computed(() => {
    const releves = this.releves().filter(r => this.garder(r.stationId));
    const temperatures = this.valeurs(releves.map(r => r.temperature));
    const humidites = this.valeurs(releves.map(r => r.humidite));
    const vents = this.valeurs(releves.map(r => r.vitesseVent));
    return [
      { titre: 'Température moyenne', valeur: mesure(this.moyenne(temperatures), '°C') },
      { titre: 'Température la plus basse', valeur: mesure(this.plusPetite(temperatures), '°C') },
      { titre: 'Température la plus haute', valeur: mesure(this.plusGrande(temperatures), '°C') },
      { titre: 'Humidité moyenne', valeur: mesure(this.moyenne(humidites), '%') },
      { titre: 'Vent le plus fort', valeur: mesure(this.plusGrande(vents), 'km/h') }
    ];
  });

  lignes = computed(() => this.resumes()
    .filter(r => this.garder(r.stationId))
    .sort((a, b) => b.jour.localeCompare(a.jour) || a.stationId - b.stationId));

  // Même échelle pour toutes les lignes, avec 2 °C de marge
  debut = computed(() => Math.floor(Math.min(...this.bornes())) - 2);
  fin = computed(() => Math.ceil(Math.max(...this.bornes())) + 2);

  position(temperature: number) {
    return (temperature - this.debut()) / (this.fin() - this.debut()) * 100;
  }

  confirmer(r: ResumeJournalier) {
    this.aConfirmer.set(undefined);
    this.supprimer.emit(r);
  }

  private bornes() {
    const temperatures = this.valeurs(this.lignes().flatMap(r => [r.tempMin, r.tempMax]));
    return temperatures.length === 0 ? [0] : temperatures;
  }

  private garder(stationId: number) {
    return this.stationChoisie() === '' || String(stationId) === this.stationChoisie();
  }

  private valeurs(liste: (number | null)[]) {
    return liste.filter((v): v is number => v !== null);
  }

  private moyenne(liste: number[]) {
    return liste.length === 0 ? null : liste.reduce((total, v) => total + v, 0) / liste.length;
  }

  private plusPetite(liste: number[]) {
    return liste.length === 0 ? null : Math.min(...liste);
  }

  private plusGrande(liste: number[]) {
    return liste.length === 0 ? null : Math.max(...liste);
  }
}
