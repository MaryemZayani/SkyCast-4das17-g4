import { Component, computed, input } from '@angular/core';
import { Releve, Station } from '../../../core/releve/releve.service';
import { dateHeure, mesure, nomStation } from '../outils';

// La dernière mesure de chaque station
@Component({
  selector: 'app-dernieres-mesures',
  templateUrl: './dernieres.html',
  styleUrls: ['./dernieres.css']
})
export class DernieresMesures {
  releves = input.required<Releve[]>();
  stations = input.required<Station[]>();

  dateHeure = dateHeure;
  mesure = mesure;
  nomStation = nomStation;

  dernieres = computed(() => {
    const parStation = new Map<number, Releve>();
    for (const r of this.releves()) {
      const actuel = parStation.get(r.stationId);
      if (!actuel || (r.dateReleve ?? '') > (actuel.dateReleve ?? '')) {
        parStation.set(r.stationId, r);
      }
    }
    return [...parStation.values()].sort((a, b) => a.stationId - b.stationId);
  });
}
