package tn.esprit.ville.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Représentation d'une région")
public class RegionDTO {

    @Schema(description = "Identifiant généré automatiquement",
            accessMode = Schema.AccessMode.READ_ONLY)
    private String id;

    @Schema(description = "Nom de la région", example = "Tunis")
    @NotBlank(message = "Le nom de la région est obligatoire")
    private String nom;

    @Schema(description = "Code de la région", example = "TUN")
    @NotBlank(message = "Le code de la région est obligatoire")
    private String codeRegion;

    @Schema(description = "Identifiant du pays auquel appartient la région",
            example = "674a1b2c3d4e5f6a7b8c9d0e")
    @NotBlank(message = "L'identifiant du pays est obligatoire")
    private String paysId;

    public RegionDTO() {
    }

    public RegionDTO(String id, String nom, String codeRegion, String paysId) {
        this.id = id;
        this.nom = nom;
        this.codeRegion = codeRegion;
        this.paysId = paysId;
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

    public String getCodeRegion() {
        return codeRegion;
    }

    public void setCodeRegion(String codeRegion) {
        this.codeRegion = codeRegion;
    }

    public String getPaysId() {
        return paysId;
    }

    public void setPaysId(String paysId) {
        this.paysId = paysId;
    }
}