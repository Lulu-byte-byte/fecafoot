package com.mbemnova.fecafoot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Donnees renvoyees au frontend pour representer une equipe.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EquipeResponseDTO {

    private Long id;
    private String nom;
    private String localisation;
    private Integer effectif;
    private String president;
    private LocalDateTime dateCreation;
    private LocalDateTime dateDerniereModification;
}
