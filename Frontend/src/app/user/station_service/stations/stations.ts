import { Component } from '@angular/core';
import { StationsPage as ListeStations } from '../../../admin/station_service/stations/stations';

@Component({
  selector: 'app-user-stations',
  imports: [ListeStations],
  templateUrl: './stations.html',
  styleUrl: './stations.css'
})
export class StationsPage {}