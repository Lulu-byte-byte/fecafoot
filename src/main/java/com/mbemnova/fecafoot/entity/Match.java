package com.mbemnova.fecafoot.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Un match programme entre deux equipes, dans un stade, a une date et une heure.
 *
 * Le statut n'est jamais fourni par l'utilisateur : il vaut CONFIRME a la
 * creation, et ne peut passer a ANNULE que via l'action d'annulation.
 */
@Entity
@Table(name = "matchs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "L'equipe recevant le match (equipe a domicile) est obligatoire")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipe_domicile_id", nullable = false)
    private Equipe equipeDomicile;

    @NotNull(message = "L'equipe qui se deplace (equipe exterieure) est obligatoire")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipe_exterieur_id", nullable = false)
    private Equipe equipeExterieur;

    @NotNull(message = "Le stade du match est obligatoire")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stade_id", nullable = false)
    private Stade stade;

    @NotNull(message = "La date du match est obligatoire")
    @FutureOrPresent(message = "La date du match ne peut pas etre dans le passe")
    @Column(nullable = false)
    private LocalDate date;

    @NotNull(message = "L'heure du coup d'envoi est obligatoire")
    @Column(nullable = false)
    private LocalTime heure;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutMatch statut;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime dateDerniereModification;
}
