import { Component } from '@angular/core';
import { EspaceRapports } from '../../../shared/rapport/espace/espace';

@Component({
  selector: 'app-rapports',
  imports: [EspaceRapports],
  template: '<app-espace-rapports [admin]="true" />'
})
export class RapportsPage {}
