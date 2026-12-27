import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { Prevision, PrevisionService } from '../../../core/prevision/prevision.service';
import { VilleService } from '../../../core/ville/ville.service';
import { Ciel } from '../ciel/ciel';
import { Ville, condition, dateDuJour, dateLongue, messageErreur, nombre } from '../outils';

interface Jour {
  date: string;
  nom: string;
  numero: number;
  prevision?: Prevision;
}

// Les prévisions d'une ville sur 7 jours : écran public, réutilisé par user et admin
@Component({
  selector: 'app-semaine-previsions',
  imports: [Ciel],
  templateUrl: './semaine.html',
  styleUrls: ['../prevision.css', './semaine.css']
})
export class SemainePrevisions implements OnInit {
  private previsionService = inject(PrevisionService);
  private villeService = inject(VilleService);

  villes = signal<Ville[]>([]);
  villeId = signal('');
  previsions = signal<Prevision[]>([]);
  dateChoisie = signal(dateDuJour());
  chargement = signal(true);
  erreur = signal('');

  // Fonctions utilisées dans le HTML
  condition = condition;
  dateLongue = dateLongue;
  nombre = nombre;

  // Toujours 7 jours, même si certains n'ont pas encore de prévision
  jours = computed<Jour[]>(() =>
    [0, 1, 2, 3, 4, 5, 6].map(i => {
      const date = dateDuJour(i);
      return {
        date,
        nom: i === 0 ? "Aujourd'hui" : dateLongue(date).split(' ')[0],
        numero: Number(date.slice(8)),
        prevision: this.previsions().find(p => p.datePrevision === date)
      };
    })
  );

  indexChoisi = computed(() =>
    this.jours().findIndex(jour => jour.date === this.dateChoisie())
  );

  // Une liste de 0 ou 1 élément : Angular recrée le bloc à chaque jour choisi,
  // ce qui relance l'animation d'entrée
  selection = computed(() => {
    const prevision = this.jours()[this.indexChoisi()]?.prevision;
    return prevision ? [prevision] : [];
  });

  nomVille = computed(() =>
    this.villes().find(ville => ville.id === this.villeId())?.nom ?? ''
  );

  // ----- Courbe des températures (dessin de 700 x 100) -----
  private plusBasse = computed(() => Math.min(...this.previsions().map(p => p.temperatureMin)));
  private plusHaute = computed(() => Math.max(...this.previsions().map(p => p.temperatureMax)));

  // Position verticale d'une température : 0 en haut, 100 en bas
  y(temperature: number) {
    const etendue = Math.max(1, this.plusHaute() - this.plusBasse());
    return (this.plusHaute() - temperature) / etendue * 100;
  }

  // Les jours qui se suivent forment un morceau de courbe
  private morceaux = computed(() => {
    const morceaux: { x: number; max: number; min: number }[][] = [[]];
    this.jours().forEach((jour, i) => {
      if (jour.prevision) {
        morceaux[morceaux.length - 1].push({
          x: i * 100 + 50,
          max: this.y(jour.prevision.temperatureMax),
          min: this.y(jour.prevision.temperatureMin)
        });
      } else {
        morceaux.push([]);
      }
    });
    return morceaux.filter(morceau => morceau.length > 1);
  });

  ligneMax = computed(() => this.morceaux()
    .map(m => this.courbe(m.map(p => [p.x, p.max]))).join(' '));

  ligneMin = computed(() => this.morceaux()
    .map(m => this.courbe(m.map(p => [p.x, p.min]))).join(' '));

  // Surface entre la courbe des maximales et celle des minimales
  surface = computed(() => this.morceaux().map(m => {
    const aller = this.courbe(m.map(p => [p.x, p.max]));
    const retour = this.courbe([...m].reverse().map(p => [p.x, p.min]));
    return `${aller} ${retour.replace('M', 'L')} Z`;
  }).join(' '));

  private courbe(points: number[][]) {
    return points.map(([x, y], i) => {
      if (i === 0) {
        return `M${x} ${y}`;
      }
      const [xAvant, yAvant] = points[i - 1];
      const milieu = (x + xAvant) / 2;
      return `C${milieu} ${yAvant} ${milieu} ${y} ${x} ${y}`;
    }).join(' ');
  }

  // ----- Chargement -----
  ngOnInit() {
    this.villeService.getAll<Ville>('/api/villes').subscribe({
      next: villes => {
        this.villes.set(villes);
        if (villes.length > 0) {
          this.choisirVille(villes[0].id);
        } else {
          this.chargement.set(false);
        }
      },
      error: erreur => this.echec(erreur)
    });
  }

  choisirVille(id: string) {
    this.villeId.set(id);
    this.chargement.set(true);
    this.erreur.set('');
    this.previsionService.getSeptJours(id).subscribe({
      next: previsions => {
        this.previsions.set(previsions);
        // Se placer sur le premier jour qui a une prévision
        this.dateChoisie.set(previsions[0]?.datePrevision ?? dateDuJour());
        this.chargement.set(false);
      },
      error: erreur => this.echec(erreur)
    });
  }

  private echec(erreur: HttpErrorResponse) {
    this.previsions.set([]);
    this.erreur.set(messageErreur(erreur));
    this.chargement.set(false);
  }
}
