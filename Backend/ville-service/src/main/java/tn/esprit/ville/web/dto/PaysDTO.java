package tn.esprit.ville.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Représentation d'un pays")
public class PaysDTO {

    @Schema(description = "Identifiant généré automatiquement",
            accessMode = Schema.AccessMode.READ_ONLY)
    private String id;

    @Schema(description = "Nom du pays", example = "Tunisie")
    @NotBlank(message = "Le nom du pays est obligatoire")
    private String nom;

    @Schema(description = "Code ISO du pays (2 ou 3 caractères, unique)", example = "TN")
    @NotBlank(message = "Le code ISO est obligatoire")
    @Size(min = 2, max = 3,
            message = "Le code ISO doit contenir 2 ou 3 caractères")
    private String codeISO;

    public PaysDTO() {
    }

    public PaysDTO(String id, String nom, String codeISO) {
        this.id = id;
        this.nom = nom;
        this.codeISO = codeISO;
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

    public String getCodeISO() {
        return codeISO;
    }

    public void setCodeISO(String codeISO) {
        this.codeISO = codeISO;
    }
}