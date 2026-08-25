package com.mbemnova.fecafoot.service;

import com.mbemnova.fecafoot.dto.EquipeRequestDTO;
import com.mbemnova.fecafoot.dto.EquipeResponseDTO;
import com.mbemnova.fecafoot.entity.Equipe;
import com.mbemnova.fecafoot.exception.RessourceNonTrouveeException;
import com.mbemnova.fecafoot.repository.EquipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Contient toute la logique metier liee aux equipes : creation, consultation,
 * modification et suppression.
 */
@Service
@RequiredArgsConstructor
public class EquipeService {

    private final EquipeRepository equipeRepository;

    @Transactional
    public EquipeResponseDTO creerEquipe(EquipeRequestDTO donnees) {
        Equipe nouvelleEquipe = new Equipe();
        appliquerDonnees(nouvelleEquipe, donnees);
        Equipe equipeEnregistree = equipeRepository.save(nouvelleEquipe);
        return versDto(equipeEnregistree);
    }

    @Transactional(readOnly = true)
    public List<EquipeResponseDTO> listerToutesLesEquipes() {
        return equipeRepository.findAll()
                .stream()
                .map(this::versDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public EquipeResponseDTO recupererEquipeParId(Long id) {
        return versDto(trouverEquipeOuLeverErreur(id));
    }

    @Transactional
    public EquipeResponseDTO modifierEquipe(Long id, EquipeRequestDTO donnees) {
        Equipe equipeExistante = trouverEquipeOuLeverErreur(id);
        appliquerDonnees(equipeExistante, donnees);
        Equipe equipeMiseAJour = equipeRepository.save(equipeExistante);
        return versDto(equipeMiseAJour);
    }

    @Transactional
    public void supprimerEquipe(Long id) {
        Equipe equipe = trouverEquipeOuLeverErreur(id);
        equipeRepository.delete(equipe);
    }

    /**
     * Recupere l'entite Equipe a partir de son id, pour un usage interne
     * (par exemple depuis le service Match), en levant une erreur claire
     * si l'equipe n'existe pas.
     */
    @Transactional(readOnly = true)
    public Equipe trouverEquipeOuLeverErreur(Long id) {
        return equipeRepository.findById(id)
                .orElseThrow(() -> new RessourceNonTrouveeException("Aucune equipe trouvee avec l'id " + id));
    }

    private void appliquerDonnees(Equipe equipe, EquipeRequestDTO donnees) {
        equipe.setNom(donnees.getNom());
        equipe.setLocalisation(donnees.getLocalisation());
        equipe.setEffectif(donnees.getEffectif());
        equipe.setPresident(donnees.getPresident());
    }

    private EquipeResponseDTO versDto(Equipe equipe) {
        return new EquipeResponseDTO(
                equipe.getId(),
                equipe.getNom(),
                equipe.getLocalisation(),
                equipe.getEffectif(),
                equipe.getPresident(),
                equipe.getDateCreation(),
                equipe.getDateDerniereModification()
        );
    }
}
