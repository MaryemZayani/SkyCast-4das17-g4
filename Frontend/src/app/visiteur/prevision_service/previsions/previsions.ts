import { Component } from '@angular/core';
import { SemainePrevisions } from '../../../shared/prevision/semaine/semaine';

// Page publique : aucune connexion nécessaire
@Component({
  selector: 'app-previsions',
  imports: [SemainePrevisions],
  templateUrl: './previsions.html',
  styleUrls: ['../../../shared/prevision/prevision.css', './previsions.css']
})
export class PrevisionsPage {}
