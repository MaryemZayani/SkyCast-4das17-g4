package tn.esprit.skycast.stationservice.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import tn.esprit.skycast.stationservice.domain.Station;
import tn.esprit.skycast.stationservice.service.IStationService;
import tn.esprit.skycast.stationservice.web.dto.StationDTO;
import tn.esprit.skycast.stationservice.web.mapper.IStationMapper;
import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.util.List;

@RestController
@RequestMapping("/api/stations")
@RequiredArgsConstructor
@Tag(name = "Stations", description = "Gestion des stations meteorologiques")
public class StationController {

    private final IStationService stationService;
    private final IStationMapper stationMapper;

    @Operation(summary = "Ajouter une station")
    @ApiResponse(responseCode = "201", description = "Station creee")
    @PreAuthorize("hasRole('admin')")
    @PostMapping
    public ResponseEntity<StationDTO> addStation(
            @Valid @RequestBody StationDTO stationDTO) {

        StationDTO result = stationMapper.toDTO(
                stationService.addStation(
                        stationMapper.toEntity(stationDTO)));

        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @Operation(summary = "Afficher les stations avec filtre par ville")
    @ApiResponse(responseCode = "200", description = "Liste des stations")
    @PreAuthorize("hasAnyRole('admin', 'user')")
    @GetMapping
    public List<StationDTO> getAllStations(
            @RequestParam(name = "villeId", required = false) String villeId) {

        List<Station> stations;
        if (villeId != null) {
            stations = stationService.getStationsByVilleId(villeId);
        } else {
            stations = stationService.getAllStations();
        }

        return stations.stream()
                .map(stationMapper::toDTO)
                .toList();
    }

    @Operation(summary = "Rechercher une station par ID")
    @ApiResponse(responseCode = "200", description = "Station trouvee")
    @PreAuthorize("hasAnyRole('admin', 'user')")
    @GetMapping("/{id}")
    public StationDTO getStationById(@PathVariable Long id) {

        return stationMapper.toDTO(
                stationService.getStationById(id));
    }

    @Operation(summary = "Modifier une station")
    @ApiResponse(responseCode = "200", description = "Station modifiee")
    @PreAuthorize("hasRole('admin')")
    @PutMapping("/{id}")
    public StationDTO updateStation(
            @PathVariable Long id,
            @Valid @RequestBody StationDTO stationDTO) {

        return stationMapper.toDTO(
                stationService.updateStation(
                        id, stationMapper.toEntity(stationDTO)));
    }

    @Operation(summary = "Supprimer une station")
    @ApiResponse(responseCode = "204", description = "Station supprimee")
    @PreAuthorize("hasRole('admin')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStation(@PathVariable Long id) {

        stationService.deleteStation(id);

        return ResponseEntity.noContent().build();
    }
}