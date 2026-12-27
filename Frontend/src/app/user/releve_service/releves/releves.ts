import { Component, OnInit, inject, signal } from '@angular/core';
import { deconnecter, keycloak } from '../../../core/auth/keycloak';
import { Releve, ReleveService, Station } from '../../../core/releve/releve.service';
import { DernieresMesures } from '../../../shared/releve/dernieres/dernieres';
import { TableauReleves } from '../../../shared/releve/tableau/tableau';
import { messageErreur } from '../../../shared/releve/outils';

// Utilisateur connecté : consultation seulement
@Component({
  selector: 'app-releves',
  imports: [DernieresMesures, TableauReleves],
  templateUrl: './releves.html',
  styleUrls: ['../../../shared/prevision/prevision.css', './releves.css']
})
export class RelevesPage implements OnInit {
  private releveService = inject(ReleveService);

  utilisateur: string = keycloak.tokenParsed?.['preferred_username'] ?? '';
  deconnecter = deconnecter;

  releves = signal<Releve[]>([]);
  stations = signal<Station[]>([]);
  erreur = signal('');

  ngOnInit() {
    this.releveService.getAll().subscribe({
      next: releves => this.releves.set(releves),
      error: erreur => this.erreur.set(messageErreur(erreur))
    });
    // Sans Station, la page marche quand même : on affiche le numéro de la station
    this.releveService.getStations().subscribe({
      next: stations => this.stations.set(stations),
      error: () => this.stations.set([])
    });
  }
}
