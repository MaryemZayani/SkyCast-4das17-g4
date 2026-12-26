package tn.esprit.ville.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import tn.esprit.ville.entity.NiveauAlerte;

@Schema(description = "Représentation d'une ville")
public class VilleDTO {

    @Schema(description = "Identifiant généré automatiquement",
            accessMode = Schema.AccessMode.READ_ONLY)
    private String id;

    @Schema(description = "Nom de la ville", example = "Tunis")
    @NotBlank(message = "Le nom de la ville est obligatoire")
    private String nom;

    @Schema(description = "Code postal", example = "1000")
    @NotBlank(message = "Le code postal est obligatoire")
    private String codePostal;

    @Schema(description = "Latitude (entre -90 et 90)", example = "36.8065")
    @NotNull(message = "La latitude est obligatoire")
    @DecimalMin(value = "-90.0", message = "La latitude doit être supérieure ou égale à -90")
    @DecimalMax(value = "90.0", message = "La latitude doit être inférieure ou égale à 90")
    private Double latitude;

    @Schema(description = "Longitude (entre -180 et 180)", example = "10.1815")
    @NotNull(message = "La longitude est obligatoire")
    @DecimalMin(value = "-180.0", message = "La longitude doit être supérieure ou égale à -180")
    @DecimalMax(value = "180.0", message = "La longitude doit être inférieure ou égale à 180")
    private Double longitude;

    @Schema(description = "Fuseau horaire", example = "Africa/Tunis")
    @NotBlank(message = "Le fuseau horaire est obligatoire")
    private String fuseauHoraire;

    @Schema(description = "Population (positive ou nulle)", example = "638845")
    @NotNull(message = "La population est obligatoire")
    @PositiveOrZero(message = "La population doit être positive ou égale à zéro")
    private Integer population;

    @Schema(description = "Identifiant de la région à laquelle appartient la ville",
            example = "674a1b2c3d4e5f6a7b8c9d0f")
    @NotBlank(message = "L'identifiant de la région est obligatoire")
    private String regionId;

    @Schema(description = "Niveau d'alerte reçu d'alerte-service", example = "VERT",
            accessMode = Schema.AccessMode.READ_ONLY)
    private NiveauAlerte niveauAlerte;

    @Schema(description = "Nombre de stations actives reçu de station-service", example = "0",
            accessMode = Schema.AccessMode.READ_ONLY)
    private Integer nbStationsActives;

    public VilleDTO() {
    }

    public VilleDTO(String id, String nom, String codePostal,
                    Double latitude, Double longitude,
                    String fuseauHoraire, Integer population,
                    String regionId) {
        this.id = id;
        this.nom = nom;
        this.codePostal = codePostal;
        this.latitude = latitude;
        this.longitude = longitude;
        this.fuseauHoraire = fuseauHoraire;
        this.population = population;
        this.regionId = regionId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getCodePostal() {
        return codePostal;
    }

    public void setCodePostal(String codePostal) {
        this.codePostal = codePostal;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getFuseauHoraire() {
        return fuseauHoraire;
    }

    public void setFuseauHoraire(String fuseauHoraire) {
        this.fuseauHoraire = fuseauHoraire;
    }

    public Integer getPopulation() {
        return population;
    }

    public void setPopulation(Integer population) {
        this.population = population;
    }

    public String getRegionId() {
        return regionId;
    }

    public void setRegionId(String regionId) {
        this.regionId = regionId;
    }

    public NiveauAlerte getNiveauAlerte() {
        return niveauAlerte;
    }

    public void setNiveauAlerte(NiveauAlerte niveauAlerte) {
        this.niveauAlerte = niveauAlerte;
    }

    public Integer getNbStationsActives() {
        return nbStationsActives;
    }

    public void setNbStationsActives(Integer nbStationsActives) {
        this.nbStationsActives = nbStationsActives;
    }
}