import { Component, computed, input, output, signal } from '@angular/core';
import { Releve, Station } from '../../../core/releve/releve.service';
import { dateHeure, direction, mesure, nomStation } from '../outils';

// Le tableau des relevés. Les boutons apparaissent seulement pour l'admin.
@Component({
  selector: 'app-tableau-releves',
  templateUrl: './tableau.html',
  styleUrls: ['../../prevision/prevision.css', '../releve.css']
})
export class TableauReleves {
  releves = input.required<Releve[]>();
  stations = input.required<Station[]>();
  admin = input(false);

  modifier = output<Releve>();
  supprimer = output<Releve>();

  stationChoisie = signal('');
  jourChoisi = signal('');
  limite = signal(20);
  aConfirmer = signal<number | undefined>(undefined);

  dateHeure = dateHeure;
  direction = direction;
  mesure = mesure;
  nomStation = nomStation;

  // Seulement les stations qui ont au moins un relevé
  numeros = computed(() =>
    [...new Set(this.releves().map(r => r.stationId))].sort((a, b) => a - b));

  // Se recalcule tout seul quand un filtre ou les données changent
  lignes = computed(() => this.releves()
    .filter(r => this.stationChoisie() === '' || String(r.stationId) === this.stationChoisie())
    .filter(r => this.jourChoisi() === '' || (r.dateReleve ?? '').startsWith(this.jourChoisi()))
    .sort((a, b) => (b.dateReleve ?? '').localeCompare(a.dateReleve ?? '')));

  confirmer(r: Releve) {
    this.aConfirmer.set(undefined);
    this.supprimer.emit(r);
  }
}
