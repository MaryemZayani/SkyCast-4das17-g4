import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { deconnecter, keycloak } from '../../../core/auth/keycloak';
import { Releve, ReleveService, ResumeJournalier, Station } from '../../../core/releve/releve.service';
import { BilanReleves } from '../../../shared/releve/bilan/bilan';
import { dateDuJour } from '../../../shared/prevision/outils';
import { messageErreur } from '../../../shared/releve/outils';

// Administrateur : consulter, calculer et supprimer les résumés journaliers
@Component({
  selector: 'app-statistiques',
  imports: [FormsModule, BilanReleves],
  templateUrl: './statistiques.html',
  styleUrls: [
    '../../../shared/prevision/prevision.css',
    '../../../shared/releve/releve.css',
    './statistiques.css'
  ]
})
export class StatistiquesPage implements OnInit {
  private releveService = inject(ReleveService);

  utilisateur: string = keycloak.tokenParsed?.['preferred_username'] ?? '';
  deconnecter = deconnecter;

  releves = signal<Releve[]>([]);
  resumes = signal<ResumeJournalier[]>([]);
  stations = signal<Station[]>([]);
  succes = signal('');
  erreur = signal('');
  envoi = signal(false);
  private minuteur?: ReturnType<typeof setTimeout>;

  // Résumé à calculer
  stationId: number | null = null;
  jour = dateDuJour();

  ngOnInit() {
    this.releveService.getAll().subscribe({
      next: releves => this.releves.set(releves),
      error: erreur => this.echec(erreur)
    });
    this.releveService.getStations().subscribe({
      next: stations => this.stations.set(stations),
      error: () => this.stations.set([])
    });
    this.chargerResumes();
  }

  chargerResumes() {
    this.releveService.getResumes().subscribe({
      next: resumes => this.resumes.set(resumes),
      error: erreur => this.echec(erreur)
    });
  }

  calculer() {
    if (!this.stationId || !this.jour) {
      this.effacerMessages();
      this.erreur.set('Choisissez une station et un jour.');
      return;
    }
    this.lancerCalcul(this.stationId, this.jour);
  }

  recalculer(r: ResumeJournalier) {
    this.lancerCalcul(r.stationId, r.jour);
  }

  supprimer(r: ResumeJournalier) {
    this.effacerMessages();
    this.releveService.supprimerResume(r.id).subscribe({
      next: () => this.reussite('Résumé supprimé. Les relevés sont conservés.'),
      error: erreur => this.echec(erreur, 'Ce résumé a déjà été supprimé.')
    });
  }

  // Le back crée le résumé du jour, ou met à jour celui qui existe
  private lancerCalcul(stationId: number, jour: string) {
    this.effacerMessages();
    this.envoi.set(true);
    this.releveService.calculerResume(stationId, jour).subscribe({
      next: () => this.reussite('Résumé calculé.'),
      error: erreur => this.echec(erreur, 'Aucun relevé pour cette station ce jour-là.')
    });
  }

  private effacerMessages() {
    this.succes.set('');
    this.erreur.set('');
  }

  private reussite(message: string) {
    this.envoi.set(false);
    this.succes.set(message);
    clearTimeout(this.minuteur);
    this.minuteur = setTimeout(() => this.succes.set(''), 5000);
    this.chargerResumes();
  }

  private echec(erreur: HttpErrorResponse, introuvable?: string) {
    this.envoi.set(false);
    this.erreur.set(messageErreur(erreur, introuvable));
  }
}
