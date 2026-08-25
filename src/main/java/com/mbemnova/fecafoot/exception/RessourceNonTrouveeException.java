package com.mbemnova.fecafoot.exception;

/**
 * Levee lorsqu'on demande une ressource (stade, equipe, match) qui n'existe pas en base.
 * Traduite en reponse HTTP 404 par le gestionnaire global d'exceptions.
 */
public class RessourceNonTrouveeException extends RuntimeException {

    public RessourceNonTrouveeException(String message) {
        super(message);
    }
}
