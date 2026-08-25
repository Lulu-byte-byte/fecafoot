package com.mbemnova.fecafoot.dto;

import com.mbemnova.fecafoot.entity.StatutMatch;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Donnees renvoyees au frontend pour representer un match.
 *
 * Contient des informations lisibles sur les deux equipes et le stade
 * (et pas seulement leurs identifiants), afin que le frontend n'ait pas
 * besoin de faire d'appels supplementaires pour les afficher.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchResponseDTO {

    private Long id;

    private Long equipeDomicileId;
    private String equipeDomicileNom;

    private Long equipeExterieurId;
    private String equipeExterieurNom;

    private Long stadeId;
    private String stadeNom;
    private String stadeLocalisation;

    private LocalDate date;
    private LocalTime heure;
    private StatutMatch statut;

    private LocalDateTime dateCreation;
    private LocalDateTime dateDerniereModification;
}
