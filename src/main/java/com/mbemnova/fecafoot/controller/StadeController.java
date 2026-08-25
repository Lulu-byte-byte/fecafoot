package com.mbemnova.fecafoot.controller;

import com.mbemnova.fecafoot.dto.StadeRequestDTO;
import com.mbemnova.fecafoot.dto.StadeResponseDTO;
import com.mbemnova.fecafoot.service.StadeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stades")
@RequiredArgsConstructor
@Tag(name = "Stades", description = "Gestion des stades mis a disposition pour le tournoi")
public class StadeController {

    private final StadeService stadeService;

    @Operation(summary = "Enregistrer un nouveau stade")
    @PostMapping
    public ResponseEntity<StadeResponseDTO> creerStade(@Valid @RequestBody StadeRequestDTO donnees) {
        StadeResponseDTO stadeCree = stadeService.creerStade(donnees);
        return ResponseEntity.status(HttpStatus.CREATED).body(stadeCree);
    }

    @Operation(summary = "Recuperer la liste de tous les stades")
    @GetMapping
    public ResponseEntity<List<StadeResponseDTO>> listerStades() {
        return ResponseEntity.ok(stadeService.listerTousLesStades());
    }

    @Operation(summary = "Recuperer un stade precis par son identifiant")
    @GetMapping("/{id}")
    public ResponseEntity<StadeResponseDTO> recupererStade(@PathVariable Long id) {
        return ResponseEntity.ok(stadeService.recupererStadeParId(id));
    }

    @Operation(summary = "Modifier un stade existant")
    @PutMapping("/{id}")
    public ResponseEntity<StadeResponseDTO> modifierStade(@PathVariable Long id,
                                                            @Valid @RequestBody StadeRequestDTO donnees) {
        return ResponseEntity.ok(stadeService.modifierStade(id, donnees));
    }

    @Operation(summary = "Supprimer un stade")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerStade(@PathVariable Long id) {
        stadeService.supprimerStade(id);
        return ResponseEntity.noContent().build();
    }
}
