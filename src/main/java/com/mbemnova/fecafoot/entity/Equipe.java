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
 * Une equipe inscrite au tournoi national.
 */
@Entity
@Table(name = "equipes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Equipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom de l'equipe est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom de l'equipe doit contenir entre 2 et 100 caracteres")
    @Column(nullable = false, length = 100)
    private String nom;

    @NotBlank(message = "La localisation est obligatoire")
    @Size(min = 2, max = 100, message = "La localisation doit contenir entre 2 et 100 caracteres")
    @Column(nullable = false, length = 100)
    private String localisation;

    @NotNull(message = "L'effectif est obligatoire")
    @Min(value = 11, message = "Une equipe doit compter au moins 11 joueurs pour etre alignee")
    @Max(value = 30, message = "Une equipe ne peut pas compter plus de 30 joueurs")
    @Column(nullable = false)
    private Integer effectif;

    @NotBlank(message = "Le nom du president est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom du president doit contenir entre 2 et 100 caracteres")
    @Column(nullable = false, length = 100)
    private String president;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime dateDerniereModification;
}
