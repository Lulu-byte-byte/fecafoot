package com.mbemnova.fecafoot.entity;

/**
 * Represente l'etat d'un match programme.
 *
 * CONFIRME : le match est actif, il compte dans les regles de non-conflit.
 * ANNULE   : le match a ete annule. Il reste en base pour l'historique et
 *            les statistiques, mais libere le stade et les deux equipes
 *            pour ce creneau (date + heure).
 */
public enum StatutMatch {
    CONFIRME,
    ANNULE
}
