package com.mbemnova.fecafoot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Les quatre statistiques affichees sur le tableau de bord du tournoi.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatistiquesResponseDTO {

    private long nombreEquipesInscrites;
    private long nombreStadesEnregistres;
    private long nombreMatchsProgrammes;
    private long nombreMatchsAnnules;
}
