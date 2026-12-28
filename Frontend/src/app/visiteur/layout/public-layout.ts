import { deconnecter, erreurInscription, inscrire, keycloak } from '../../core/auth/keycloak';
import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';


@Component({
  selector: 'app-visiteur-layout',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  templateUrl: './public-layout.html',
  styleUrl: './public-layout.css'
})
export class PublicLayout {
  readonly keycloak = keycloak;
  readonly inscrire = inscrire;
  readonly erreurInscription = erreurInscription;
  readonly deconnecter = deconnecter;
  links = [['Accueil','/'], ['Villes','/villes'], ['Stations','/stations'], ['Prévisions','/previsions'], ['Alertes','/alertes'], ['À propos','/a-propos']];
}
