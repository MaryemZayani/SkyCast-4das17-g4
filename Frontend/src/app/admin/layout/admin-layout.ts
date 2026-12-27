import { deconnecter, keycloak } from '../../core/auth/keycloak';
import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-admin-layout',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  templateUrl: './admin-layout.html',
  styleUrl: './admin-layout.css'
})
export class AdminLayout {
  readonly keycloak = keycloak;
  readonly deconnecter = deconnecter;
  icons = [
    'home', 'city', 'station', 'chart', 'cloud', 'bell', 'pie', 'rapport', 'settings', 'user'
  ];
  query = '';
  links = [
    ['Dashboard', '/admin/dashboard'],
    ['Villes', '/admin/villes'],
    ['Stations', '/admin/stations'],
    ['Relevés', '/admin/releves'],
    ['Prévisions', '/admin/previsions'],
    ['Alertes', '/admin/alertes'],
    ['Statistiques', '/admin/statistiques'],
    ['Rapports', '/admin/rapports'],
    ['Capteurs', '/admin/capteurs'],
    ['Administration', '/admin/utilisateurs']
  ];
}
