package com.mbemnova.fecafoot.service;

import com.mbemnova.fecafoot.dto.StadeRequestDTO;
import com.mbemnova.fecafoot.dto.StadeResponseDTO;
import com.mbemnova.fecafoot.entity.Stade;
import com.mbemnova.fecafoot.exception.RessourceNonTrouveeException;
import com.mbemnova.fecafoot.repository.StadeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Contient toute la logique metier liee aux stades : creation, consultation,
 * modification et suppression.
 */
@Service
@RequiredArgsConstructor
public class StadeService {

    private final StadeRepository stadeRepository;

    @Transactional
    public StadeResponseDTO creerStade(StadeRequestDTO donnees) {
        Stade nouveauStade = new Stade();
        appliquerDonnees(nouveauStade, donnees);
        Stade stadeEnregistre = stadeRepository.save(nouveauStade);
        return versDto(stadeEnregistre);
    }

    @Transactional(readOnly = true)
    public List<StadeResponseDTO> listerTousLesStades() {
        return stadeRepository.findAll()
                .stream()
                .map(this::versDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public StadeResponseDTO recupererStadeParId(Long id) {
        return versDto(trouverStadeOuLeverErreur(id));
    }

    @Transactional
    public StadeResponseDTO modifierStade(Long id, StadeRequestDTO donnees) {
        Stade stadeExistant = trouverStadeOuLeverErreur(id);
        appliquerDonnees(stadeExistant, donnees);
        Stade stadeMisAJour = stadeRepository.save(stadeExistant);
        return versDto(stadeMisAJour);
    }

    @Transactional
    public void supprimerStade(Long id) {
        Stade stade = trouverStadeOuLeverErreur(id);
        stadeRepository.delete(stade);
    }

    /**
     * Recupere l'entite Stade a partir de son id, pour un usage interne
     * (par exemple depuis le service Match), en levant une erreur claire
     * si le stade n'existe pas.
     */
    @Transactional(readOnly = true)
    public Stade trouverStadeOuLeverErreur(Long id) {
        return stadeRepository.findById(id)
                .orElseThrow(() -> new RessourceNonTrouveeException("Aucun stade trouve avec l'id " + id));
    }

    private void appliquerDonnees(Stade stade, StadeRequestDTO donnees) {
        stade.setNom(donnees.getNom());
        stade.setLocalisation(donnees.getLocalisation());
        stade.setCapacite(donnees.getCapacite());
        stade.setParking(donnees.getParking());
    }

    private StadeResponseDTO versDto(Stade stade) {
        return new StadeResponseDTO(
                stade.getId(),
                stade.getNom(),
                stade.getLocalisation(),
                stade.getCapacite(),
                stade.getParking(),
                stade.getDateCreation(),
                stade.getDateDerniereModification()
        );
    }
}
