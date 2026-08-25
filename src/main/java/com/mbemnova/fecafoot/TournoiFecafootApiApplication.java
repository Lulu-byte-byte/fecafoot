package com.mbemnova.fecafoot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entree de l'application.
 *
 * API de gestion du tournoi national FECAFOOT, developpee par MbemNova :
 * enregistrement des stades et des equipes, programmation des matchs sans
 * conflit de calendrier, et acces securise par connexion Google.
 */
@SpringBootApplication
public class TournoiFecafootApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(TournoiFecafootApiApplication.class, args);
    }
}
