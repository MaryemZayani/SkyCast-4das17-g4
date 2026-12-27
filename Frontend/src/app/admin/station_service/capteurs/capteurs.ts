import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Gestion } from '../gestion';
import { Capteur, Station, types, normaliser } from '../station-api';

@Component({
  selector: 'app-capteurs',
  imports: [FormsModule, RouterLink],
  templateUrl: './capteurs.html',
  styleUrls: ['../reseau.css', './capteurs.css']
})
export class CapteursPage extends Gestion<Capteur> {
  readonly admin = true;
  readonly collection = 'capteurs';
  types = types;
  codes = Object.keys(types) as Capteur['type'][];
  stations: Station[] = [];
  noms = new Map<number, string>();
  station = inject(ActivatedRoute).snapshot.queryParamMap.get('stationId') ?? '';
  etat = '';
  saisie: Omit<Capteur,'id'> = { type: 'TEMPERATURE', actif: true, unite: '°C', stationId: 0 };

  async charger() {
    const [capteurs, stations] = await Promise.all([
      this.lire(this.api.capteurs()), this.lire(this.api.stations()).catch(() => null)
    ]);
    this.stations = (stations ?? []).sort((a,b) => a.nom.localeCompare(b.nom, 'fr'));
    this.noms = new Map(this.stations.map(s => [s.id, s.nom]));
    if (!stations) this.avertissement.set('Stations indisponibles. Actualisez la page pour modifier les capteurs.');
    else if (!stations.length) this.avertissement.set('Créez une station avant d’ajouter un capteur.');
    if (!this.noms.has(Number(this.station))) this.station = '';
    this.lignes.set(capteurs.sort((a,b) => b.id - a.id));
  }
  get actifs() { return this.lignes().filter(c => c.actif).length; }
  get equipees() { return new Set(this.lignes().map(c => c.stationId)).size; }
  get resultats() {
    const q = normaliser(this.recherche);
    return this.lignes().filter(c => (!this.station || String(c.stationId) === this.station)
      && (!this.filtre || this.filtre === c.type) && (!this.etat || String(c.actif) === this.etat)
      && normaliser([this.types[c.type][0], c.id, c.unite, this.noms.get(c.stationId)].join(' ')).includes(q));
  }
  effacer() { this.recherche = this.filtre = this.station = this.etat = ''; this.page = 1; }
  editer(c?: Capteur) {
    this.saisie = c ? { ...c } : { type: 'TEMPERATURE', actif: true, unite: '°C', stationId: Number(this.station) };
    this.ouvrir('edition', c);
  }
  enregistrer() {
    const { type, actif, unite, stationId } = this.saisie;
    if (!unite.trim() || !this.noms.has(stationId)) {
      this.erreurForm.set('Choisissez une station et renseignez l’unité.');
      return;
    }
    this.valider(this.api.enregistrerCapteur({ type, actif, unite: unite.trim(), stationId }, this.selection?.id),
      this.selection ? 'Capteur mis à jour.' : 'Capteur ajouté.');
  }
}