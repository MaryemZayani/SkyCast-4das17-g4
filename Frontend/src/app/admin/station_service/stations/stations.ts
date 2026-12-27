import { Component, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { Gestion } from '../gestion';
import { Station, Ville, etats, normaliser } from '../station-api';

function nouvelleStation() {
  return { nom: '', villeId: '', latitude: null as number | null, longitude: null as number | null,
    altitude: null as number | null, etat: 'ACTIVE' as Station['etat'] };
}

@Component({
  selector: 'app-stations',
  imports: [FormsModule, RouterLink],
  templateUrl: './stations.html',
  styleUrls: ['../reseau.css', './stations.css']
})
export class StationsPage extends Gestion<Station> {
  readonly admin = inject(ActivatedRoute).snapshot.data['admin'] === true;
  readonly collection = 'stations';
  etats = etats;
  codes = Object.keys(etats) as Station['etat'][];
  villes: Ville[] = [];
  noms = new Map<string, string>();
  ville = '';
  saisie = nouvelleStation();

  async charger() {
    const [stations, villes] = await Promise.all([
      this.lire(this.api.stations()),
      this.lire(this.api.villes()).catch(() => null)
    ]);
    this.villes = (villes ?? []).sort((a,b) => a.nom.localeCompare(b.nom, 'fr'));
    this.noms = new Map(this.villes.map(v => [v.id, v.nom]));
    if (!villes) this.avertissement.set('Villes indisponibles. Les identifiants sont affichés à la place des noms.');
    else if (!villes.length && this.admin) this.avertissement.set('Aucune ville disponible. Créez une ville dans le service Villes, puis actualisez cette liste pour ajouter une station.');
    this.lignes.set(stations.sort((a,b) => b.id - a.id));
  }

  get resultats() {
    const q = normaliser(this.recherche);
    return this.lignes().filter(s => (!this.ville || s.villeId === this.ville)
      && (!this.filtre || this.filtre === s.etat)
      && normaliser([s.nom, this.noms.get(s.villeId), s.villeId, s.id].join(' ')).includes(q));
  }
  nombre(etat: Station['etat']) { return this.lignes().filter(s => s.etat === etat).length; }
  effacer() { this.recherche = this.filtre = this.ville = ''; this.page = 1; }

  editer(s?: Station) {
    this.saisie = s ? { ...s } : { ...nouvelleStation(), villeId: this.ville };
    this.ouvrir('edition', s);
  }
  enregistrer() {
    const { nom, villeId, latitude, longitude, altitude, etat } = this.saisie;
    if (!nom.trim() || !this.noms.has(villeId) || latitude == null || longitude == null
      || Math.abs(latitude) > 90 || Math.abs(longitude) > 180) {
      this.erreurForm.set('Vérifiez le nom, la ville et les coordonnées.');
      return;
    }
    this.valider(this.api.enregistrerStation({ nom: nom.trim(), villeId, latitude, longitude, altitude, etat },
      this.selection?.id), this.selection ? 'Station mise à jour.' : 'Station ajoutée.');
  }
}