import { Component, inject } from '@angular/core';
import { HttpBackend, HttpClient } from '@angular/common/http';
import { toSignal } from '@angular/core/rxjs-interop';
import { catchError, map, of, timeout } from 'rxjs';

interface VillePublique {
  id: string;
  nom: string;
  nbStationsActives?: number | null;
}

@Component({
  selector: 'app-stations',
  templateUrl: './stations.html',
  styleUrl: './stations.css'
})
export class StationsPage {
  // La consultation publique ne doit pas déclencher le renouvellement de session Keycloak.
  private readonly publicHttp = new HttpClient(inject(HttpBackend));
  readonly villes = toSignal(this.publicHttp.get<VillePublique[]>('/api/villes').pipe(
    timeout(12000),
    map(villes => villes.slice().sort((a, b) => a.nom.localeCompare(b.nom, 'fr'))),
    catchError(() => of(null))
  ));
}
