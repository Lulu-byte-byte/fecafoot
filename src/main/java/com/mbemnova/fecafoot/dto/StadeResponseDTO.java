package com.mbemnova.fecafoot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Donnees renvoyees au frontend pour representer un stade.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StadeResponseDTO {

    private Long id;
    private String nom;
    private String localisation;
    private Integer capacite;
    private Boolean parking;
    private LocalDateTime dateCreation;
    private LocalDateTime dateDerniereModification;
}
