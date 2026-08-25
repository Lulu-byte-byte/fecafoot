package com.mbemnova.fecafoot.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Un stade mis a disposition par la FECAFOOT pour accueillir des matchs.
 *
 * Important : la capacite en spectateurs est purement informative.
 * Elle n'a aucune influence sur les regles de programmation des matchs :
 * un stade ne peut de toute facon accueillir qu'un seul match a la fois,
 * quelle que soit sa taille.
 */
@Entity
@Table(name = "stades")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Stade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom du stade est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom du stade doit contenir entre 2 et 100 caracteres")
    @Column(nullable = false, length = 100)
    private String nom;

    @NotBlank(message = "La localisation est obligatoire")
    @Size(min = 2, max = 100, message = "La localisation doit contenir entre 2 et 100 caracteres")
    @Column(nullable = false, length = 100)
    private String localisation;

    @NotNull(message = "La capacite est obligatoire")
    @Min(value = 500, message = "La capacite minimale d'un stade est de 500 places")
    @Max(value = 60000, message = "La capacite maximale d'un stade est de 60 000 places")
    @Column(nullable = false)
    private Integer capacite;

    @NotNull(message = "Il faut preciser si le stade dispose d'un parking")
    @Column(nullable = false)
    private Boolean parking;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime dateDerniereModification;
}
