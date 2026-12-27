import { Component, OnInit, inject, signal } from '@angular/core';
import { deconnecter, keycloak } from '../../../core/auth/keycloak';
import { Releve, ReleveService, ResumeJournalier, Station } from '../../../core/releve/releve.service';
import { BilanReleves } from '../../../shared/releve/bilan/bilan';
import { messageErreur } from '../../../shared/releve/outils';

// Utilisateur connecté : consultation seulement
@Component({
  selector: 'app-statistiques',
  imports: [BilanReleves],
  templateUrl: './statistiques.html',
  styleUrls: ['../../../shared/prevision/prevision.css', './statistiques.css']
})
export class StatistiquesPage implements OnInit {
  private releveService = inject(ReleveService);

  utilisateur: string = keycloak.tokenParsed?.['preferred_username'] ?? '';
  deconnecter = deconnecter;

  releves = signal<Releve[]>([]);
  resumes = signal<ResumeJournalier[]>([]);
  stations = signal<Station[]>([]);
  erreur = signal('');

  ngOnInit() {
    this.releveService.getAll().subscribe({
      next: releves => this.releves.set(releves),
      error: erreur => this.erreur.set(messageErreur(erreur))
    });
    this.releveService.getResumes().subscribe({
      next: resumes => this.resumes.set(resumes),
      error: erreur => this.erreur.set(messageErreur(erreur))
    });
    this.releveService.getStations().subscribe({
      next: stations => this.stations.set(stations),
      error: () => this.stations.set([])
    });
  }
}
