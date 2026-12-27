import { Component, OnInit, inject, signal } from '@angular/core';
import { deconnecter, keycloak } from '../../../core/auth/keycloak';
import { Comparaison, Prevision, PrevisionService } from '../../../core/prevision/prevision.service';
import { VilleService } from '../../../core/ville/ville.service';
import { ComparaisonsPrevisions } from '../../../shared/prevision/comparaisons/comparaisons';
import { SemainePrevisions } from '../../../shared/prevision/semaine/semaine';
import { TableauPrevisions } from '../../../shared/prevision/tableau/tableau';
import { Ville, messageErreur } from '../../../shared/prevision/outils';

// Utilisateur connecté : consultation seulement
@Component({
  selector: 'app-previsions',
  imports: [SemainePrevisions, TableauPrevisions, ComparaisonsPrevisions],
  templateUrl: './previsions.html',
  styleUrls: ['../../../shared/prevision/prevision.css', './previsions.css']
})
export class PrevisionsPage implements OnInit {
  private previsionService = inject(PrevisionService);
  private villeService = inject(VilleService);

  utilisateur: string = keycloak.tokenParsed?.['preferred_username'] ?? '';
  deconnecter = deconnecter;

  onglets = ['semaine', 'liste', 'comparaisons'];
  onglet = signal('semaine');
  villes = signal<Ville[]>([]);
  previsions = signal<Prevision[]>([]);
  comparaisons = signal<Comparaison[]>([]);
  erreur = signal('');

  ngOnInit() {
    this.villeService.getAll<Ville>('/api/villes').subscribe({
      next: villes => this.villes.set(villes),
      error: erreur => this.erreur.set(messageErreur(erreur))
    });
    this.previsionService.getAll().subscribe({
      next: previsions => this.previsions.set(previsions),
      error: erreur => this.erreur.set(messageErreur(erreur))
    });
    this.previsionService.getComparaisons().subscribe({
      next: comparaisons => this.comparaisons.set(comparaisons),
      error: erreur => this.erreur.set(messageErreur(erreur))
    });
  }
}
