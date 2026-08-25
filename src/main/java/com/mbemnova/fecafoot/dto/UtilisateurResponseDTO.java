package com.mbemnova.fecafoot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Informations de l'utilisateur actuellement connecte avec son compte Google.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UtilisateurResponseDTO {

    private String nom;
    private String email;
    private String photoUrl;
}
