package fr.lns.agripartage.features.adherents.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreerAgriculteurDTO(
        @NotBlank(message = "Le nom est obligatoire.") @Size(max = 50) String nom,
        @NotBlank(message = "Le prénom est obligatoire.") @Size(max = 50) String prenom,
        @NotBlank(message = "Le téléphone mobile est obligatoire.") @Size(max = 15) String telephoneMobile,
        @NotBlank(message = "L'email est obligatoire.") @Email(message = "L'email est invalide.") @Size(max = 100) String email
) {
}
