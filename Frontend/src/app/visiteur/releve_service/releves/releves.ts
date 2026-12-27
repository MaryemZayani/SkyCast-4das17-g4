import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

// Le back réserve les relevés aux personnes connectées : cette page invite à se connecter
@Component({
  selector: 'app-releves',
  imports: [RouterLink],
  templateUrl: './releves.html',
  styleUrls: ['../../../shared/prevision/prevision.css', './releves.css']
})
export class RelevesPage {}
