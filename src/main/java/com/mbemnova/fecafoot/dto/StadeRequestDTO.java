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
 * Donnees envoyees par le frontend pour creer ou modifier un stade.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StadeRequestDTO {

    @NotBlank(message = "Le nom du stade est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom du stade doit contenir entre 2 et 100 caracteres")
    private String nom;

    @NotBlank(message = "La localisation est obligatoire")
    @Size(min = 2, max = 100, message = "La localisation doit contenir entre 2 et 100 caracteres")
    private String localisation;

    @NotNull(message = "La capacite est obligatoire")
    @Min(value = 500, message = "La capacite minimale d'un stade est de 500 places")
    @Max(value = 60000, message = "La capacite maximale d'un stade est de 60 000 places")
    private Integer capacite;

    @NotNull(message = "Il faut preciser si le stade dispose d'un parking")
    private Boolean parking;
}
