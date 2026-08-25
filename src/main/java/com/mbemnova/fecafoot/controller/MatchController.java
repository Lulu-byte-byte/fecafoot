package com.mbemnova.fecafoot.controller;

import com.mbemnova.fecafoot.dto.MatchRequestDTO;
import com.mbemnova.fecafoot.dto.MatchResponseDTO;
import com.mbemnova.fecafoot.dto.StatistiquesResponseDTO;
import com.mbemnova.fecafoot.service.MatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matchs")
@RequiredArgsConstructor
@Tag(name = "Matchs", description = "Programmation des matchs du tournoi, avec verification des regles de non-conflit")
public class MatchController {

    private final MatchService matchService;

    @Operation(summary = "Programmer un nouveau match",
            description = "Verifie les trois regles metier : equipe contre elle-meme, conflit de stade, conflit d'equipe")
    @PostMapping
    public ResponseEntity<MatchResponseDTO> creerMatch(@Valid @RequestBody MatchRequestDTO donnees) {
        MatchResponseDTO matchCree = matchService.creerMatch(donnees);
        return ResponseEntity.status(HttpStatus.CREATED).body(matchCree);
    }

    @Operation(summary = "Recuperer la liste de tous les matchs")
    @GetMapping
    public ResponseEntity<List<MatchResponseDTO>> listerMatchs() {
        return ResponseEntity.ok(matchService.listerTousLesMatchs());
    }

    @Operation(summary = "Modifier un match existant (date, heure, stade ou equipes)",
            description = "Reverifie les trois regles metier, en excluant ce match de sa propre verification")
    @PutMapping("/{id}")
    public ResponseEntity<MatchResponseDTO> modifierMatch(@PathVariable Long id,
                                                            @Valid @RequestBody MatchRequestDTO donnees) {
        return ResponseEntity.ok(matchService.modifierMatch(id, donnees));
    }

    @Operation(summary = "Annuler un match",
            description = "Passe le statut du match a ANNULE sans le supprimer ; le stade et les equipes redeviennent disponibles")
    @PutMapping("/{id}/annuler")
    public ResponseEntity<MatchResponseDTO> annulerMatch(@PathVariable Long id) {
        return ResponseEntity.ok(matchService.annulerMatch(id));
    }

    @Operation(summary = "Recuperer les quatre statistiques du tournoi")
    @GetMapping("/statistiques")
    public ResponseEntity<StatistiquesResponseDTO> recupererStatistiques() {
        return ResponseEntity.ok(matchService.calculerStatistiques());
    }
}
