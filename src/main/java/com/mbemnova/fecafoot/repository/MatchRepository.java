package com.mbemnova.fecafoot.repository;

import com.mbemnova.fecafoot.entity.Match;
import com.mbemnova.fecafoot.entity.StatutMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface MatchRepository extends JpaRepository<Match, Long> {

    /**
     * Recherche un match actif deja programme dans un stade donne,
     * a une date et une heure precises (detection de conflit de stade).
     *
     * matchIdAExclure permet d'exclure le match en cours de modification
     * de sa propre verification, lors d'une mise a jour.
     */
    @Query("""
            SELECT m FROM Match m
            WHERE m.stade.id = :stadeId
              AND m.date = :date
              AND m.heure = :heure
              AND m.statut = :statut
              AND (:matchIdAExclure IS NULL OR m.id <> :matchIdAExclure)
            """)
    Optional<Match> trouverConflitStade(
            @Param("stadeId") Long stadeId,
            @Param("date") LocalDate date,
            @Param("heure") LocalTime heure,
            @Param("statut") StatutMatch statut,
            @Param("matchIdAExclure") Long matchIdAExclure
    );

    /**
     * Recherche les matchs actifs dans lesquels une equipe donnee apparait,
     * a domicile OU a l'exterieur, a une date et une heure precises
     * (detection de conflit d'equipe).
     *
     * matchIdAExclure permet d'exclure le match en cours de modification
     * de sa propre verification, lors d'une mise a jour.
     */
    @Query("""
            SELECT m FROM Match m
            WHERE m.date = :date
              AND m.heure = :heure
              AND m.statut = :statut
              AND (m.equipeDomicile.id = :equipeId OR m.equipeExterieur.id = :equipeId)
              AND (:matchIdAExclure IS NULL OR m.id <> :matchIdAExclure)
            """)
    List<Match> trouverConflitsEquipe(
            @Param("equipeId") Long equipeId,
            @Param("date") LocalDate date,
            @Param("heure") LocalTime heure,
            @Param("statut") StatutMatch statut,
            @Param("matchIdAExclure") Long matchIdAExclure
    );

    long countByStatut(StatutMatch statut);
}
