package com.mbemnova.fecafoot.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Intercepte les exceptions levees par les controleurs et les services,
 * et les transforme en reponses HTTP claires et coherentes pour le frontend.
 */
@RestControllerAdvice
public class GestionnaireErreurs {

    /**
     * Erreurs de validation des champs (annotations @NotBlank, @Min, etc.)
     * Renvoie un code 400 avec, pour chaque champ invalide, le message d'erreur associe.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> gererErreursValidation(MethodArgumentNotValidException exception) {
        Map<String, String> erreursParChamp = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(erreur ->
                erreursParChamp.put(erreur.getField(), erreur.getDefaultMessage())
        );

        Map<String, Object> corpsReponse = new LinkedHashMap<>();
        corpsReponse.put("horodatage", LocalDateTime.now());
        corpsReponse.put("statut", HttpStatus.BAD_REQUEST.value());
        corpsReponse.put("message", "Certains champs sont invalides");
        corpsReponse.put("erreurs", erreursParChamp);

        return ResponseEntity.badRequest().body(corpsReponse);
    }

    /**
     * Ressource introuvable (stade, equipe ou match inexistant).
     */
    @ExceptionHandler(RessourceNonTrouveeException.class)
    public ResponseEntity<Map<String, Object>> gererRessourceNonTrouvee(RessourceNonTrouveeException exception) {
        return construireReponseErreur(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    /**
     * Violation d'une des regles metier du match (equipe contre elle-meme,
     * conflit de stade, conflit d'equipe).
     */
    @ExceptionHandler(ConflitMatchException.class)
    public ResponseEntity<Map<String, Object>> gererConflitMatch(ConflitMatchException exception) {
        return construireReponseErreur(HttpStatus.CONFLICT, exception.getMessage());
    }

    /**
     * Filet de securite pour toute autre erreur imprevue.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> gererErreurGenerique(Exception exception) {
        return construireReponseErreur(HttpStatus.INTERNAL_SERVER_ERROR,
                "Une erreur inattendue est survenue : " + exception.getMessage());
    }

    private ResponseEntity<Map<String, Object>> construireReponseErreur(HttpStatus statut, String message) {
        Map<String, Object> corpsReponse = new LinkedHashMap<>();
        corpsReponse.put("horodatage", LocalDateTime.now());
        corpsReponse.put("statut", statut.value());
        corpsReponse.put("message", message);
        return ResponseEntity.status(statut).body(corpsReponse);
    }
}
