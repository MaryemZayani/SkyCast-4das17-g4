import { Component, computed, input, output, signal } from '@angular/core';
import { Prevision } from '../../../core/prevision/prevision.service';
import { Ville, condition, dateCourte, dateDuJour, nombre, nomVille } from '../outils';

// Le tableau de toutes les prévisions. Les boutons apparaissent seulement pour l'admin.
@Component({
  selector: 'app-tableau-previsions',
  templateUrl: './tableau.html',
  styleUrls: ['../prevision.css', './tableau.css']
})
export class TableauPrevisions {
  // Données reçues de la page
  previsions = input.required<Prevision[]>();
  villes = input.required<Ville[]>();
  dejaComparees = input<number[]>([]);
  admin = input(false);

  // Actions envoyées à la page admin
  modifier = output<Prevision>();
  supprimer = output<Prevision>();
  comparer = output<Prevision>();

  villeChoisie = signal('');
  periode = signal('toutes');
  aConfirmer = signal<number | undefined>(undefined);

  condition = condition;
  dateCourte = dateCourte;
  nombre = nombre;
  nomVille = nomVille;

  // Se recalcule tout seul quand un filtre ou les données changent
  lignes = computed(() => {
    const aujourdhui = dateDuJour();
    return this.previsions()
      .filter(p => this.villeChoisie() === '' || p.villeId === this.villeChoisie())
      .filter(p => this.periode() === 'toutes'
        || (this.periode() === 'avenir' && p.datePrevision >= aujourdhui)
        || (this.periode() === 'passees' && p.datePrevision < aujourdhui))
      .sort((a, b) => b.datePrevision.localeCompare(a.datePrevision));
  });

  estComparee(p: Prevision) {
    return this.dejaComparees().includes(p.id!);
  }

  // On ne compare que ce qui a déjà pu être mesuré
  peutComparer(p: Prevision) {
    return !this.estComparee(p) && p.datePrevision <= dateDuJour();
  }

  confirmer(p: Prevision) {
    this.aConfirmer.set(undefined);
    this.supprimer.emit(p);
  }
}
