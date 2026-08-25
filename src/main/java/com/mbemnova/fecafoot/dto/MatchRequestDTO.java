package com.mbemnova.fecafoot.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Donnees envoyees par le frontend pour programmer ou modifier un match.
 * Le statut n'apparait volontairement pas ici : il est gere par le serveur.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchRequestDTO {

    @NotNull(message = "L'identifiant de l'equipe a domicile est obligatoire")
    private Long equipeDomicileId;

    @NotNull(message = "L'identifiant de l'equipe a l'exterieur est obligatoire")
    private Long equipeExterieurId;

    @NotNull(message = "L'identifiant du stade est obligatoire")
    private Long stadeId;

    @NotNull(message = "La date du match est obligatoire")
    @FutureOrPresent(message = "La date du match ne peut pas etre dans le passe")
    private LocalDate date;

    @NotNull(message = "L'heure du coup d'envoi est obligatoire")
    private LocalTime heure;
}
