package com.mbemnova.fecafoot.controller;

import com.mbemnova.fecafoot.dto.UtilisateurResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/utilisateur")
@Tag(name = "Utilisateur", description = "Informations sur l'utilisateur Google actuellement connecte")
public class UtilisateurController {

    /**
     * Renvoie le nom, l'email et la photo de profil de l'utilisateur
     * actuellement connecte via son compte Google.
     *
     * Le parametre OAuth2User est automatiquement rempli par Spring Security
     * a partir de la session de l'utilisateur connecte : il n'y a rien a
     * faire manuellement pour le recuperer.
     */
    @Operation(summary = "Recuperer les informations de l'utilisateur Google connecte")
    @GetMapping("/moi")
    public ResponseEntity<UtilisateurResponseDTO> recupererUtilisateurConnecte(@AuthenticationPrincipal OAuth2User utilisateurGoogle) {
        UtilisateurResponseDTO reponse = new UtilisateurResponseDTO(
                utilisateurGoogle.getAttribute("name"),
                utilisateurGoogle.getAttribute("email"),
                utilisateurGoogle.getAttribute("picture")
        );
        return ResponseEntity.ok(reponse);
    }
}
