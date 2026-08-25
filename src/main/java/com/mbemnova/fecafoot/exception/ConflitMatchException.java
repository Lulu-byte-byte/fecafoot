package com.mbemnova.fecafoot.exception;

/**
 * Levee lorsqu'une des trois regles metier du match n'est pas respectee :
 * equipe contre elle-meme, conflit de stade, ou conflit d'equipe.
 * Traduite en reponse HTTP 409 (Conflict) par le gestionnaire global d'exceptions.
 */
public class ConflitMatchException extends RuntimeException {

    public ConflitMatchException(String message) {
        super(message);
    }
}
