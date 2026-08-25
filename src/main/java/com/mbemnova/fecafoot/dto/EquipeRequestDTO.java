package com.mbemnova.fecafoot.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Donnees envoyees par le frontend pour creer ou modifier une equipe.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EquipeRequestDTO {

    @NotBlank(message = "Le nom de l'equipe est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom de l'equipe doit contenir entre 2 et 100 caracteres")
    private String nom;

    @NotBlank(message = "La localisation est obligatoire")
    @Size(min = 2, max = 100, message = "La localisation doit contenir entre 2 et 100 caracteres")
    private String localisation;

    @NotNull(message = "L'effectif est obligatoire")
    @Min(value = 11, message = "Une equipe doit compter au moins 11 joueurs pour etre alignee")
    @Max(value = 30, message = "Une equipe ne peut pas compter plus de 30 joueurs")
    private Integer effectif;

    @NotBlank(message = "Le nom du president est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom du president doit contenir entre 2 et 100 caracteres")
    private String president;
}
