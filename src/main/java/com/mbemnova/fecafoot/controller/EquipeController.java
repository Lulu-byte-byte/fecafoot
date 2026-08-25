package com.mbemnova.fecafoot.controller;

import com.mbemnova.fecafoot.dto.EquipeRequestDTO;
import com.mbemnova.fecafoot.dto.EquipeResponseDTO;
import com.mbemnova.fecafoot.service.EquipeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipes")
@RequiredArgsConstructor
@Tag(name = "Equipes", description = "Gestion des equipes inscrites au tournoi")
public class EquipeController {

    private final EquipeService equipeService;

    @Operation(summary = "Enregistrer une nouvelle equipe")
    @PostMapping
    public ResponseEntity<EquipeResponseDTO> creerEquipe(@Valid @RequestBody EquipeRequestDTO donnees) {
        EquipeResponseDTO equipeCreee = equipeService.creerEquipe(donnees);
        return ResponseEntity.status(HttpStatus.CREATED).body(equipeCreee);
    }

    @Operation(summary = "Recuperer la liste de toutes les equipes")
    @GetMapping
    public ResponseEntity<List<EquipeResponseDTO>> listerEquipes() {
        return ResponseEntity.ok(equipeService.listerToutesLesEquipes());
    }

    @Operation(summary = "Recuperer une equipe precise par son identifiant")
    @GetMapping("/{id}")
    public ResponseEntity<EquipeResponseDTO> recupererEquipe(@PathVariable Long id) {
        return ResponseEntity.ok(equipeService.recupererEquipeParId(id));
    }

    @Operation(summary = "Modifier une equipe existante")
    @PutMapping("/{id}")
    public ResponseEntity<EquipeResponseDTO> modifierEquipe(@PathVariable Long id,
                                                              @Valid @RequestBody EquipeRequestDTO donnees) {
        return ResponseEntity.ok(equipeService.modifierEquipe(id, donnees));
    }

    @Operation(summary = "Supprimer une equipe")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerEquipe(@PathVariable Long id) {
        equipeService.supprimerEquipe(id);
        return ResponseEntity.noContent().build();
    }
}
