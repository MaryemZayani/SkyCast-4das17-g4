import { Component, computed, input } from '@angular/core';
import { NiveauAlerte, Ville, niveaux } from '../../../core/ville/ville.service';

// Fiche détaillée d'une ville : utilisée par la fenêtre Détails (user) et la vue détail (admin)
@Component({
  selector: 'app-fiche-ville',
  templateUrl: './fiche.html',
  styleUrl: './fiche.css'
})
export class FicheVille {
  ville = input.required<Ville>();
  region = input('');
  pays = input('');
  // Couleur du bandeau : bleu chez user, jaune chez admin
  theme = input<'bleu' | 'jaune'>('bleu');

  niveau = computed<NiveauAlerte>(() => this.ville().niveauAlerte ?? 'VERT');
  alerte = computed(() => niveaux[this.niveau()]);

  // Heure locale calculée à partir du fuseau horaire enregistré pour la ville
  heureLocale = computed(() => {
    try {
      return new Date().toLocaleTimeString('fr-FR', { timeZone: this.ville().fuseauHoraire, hour: '2-digit', minute: '2-digit' });
    } catch {
      return '—';
    }
  });

  latitude = computed(() => Math.abs(this.ville().latitude).toFixed(4) + '° ' + (this.ville().latitude >= 0 ? 'N' : 'S'));
  longitude = computed(() => Math.abs(this.ville().longitude).toFixed(4) + '° ' + (this.ville().longitude >= 0 ? 'E' : 'O'));

  message = computed(() => ({
    VERT: 'Aucune alerte météo en cours pour cette ville.',
    JAUNE: 'Soyez attentif : un phénomène météo est possible.',
    ORANGE: 'Soyez très vigilant : un phénomène dangereux est prévu.',
    ROUGE: 'Vigilance absolue : un phénomène dangereux d’intensité exceptionnelle est prévu.'
  })[this.niveau()]);
}
