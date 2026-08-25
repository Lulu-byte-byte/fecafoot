package com.mbemnova.fecafoot.service;

import com.mbemnova.fecafoot.dto.MatchRequestDTO;
import com.mbemnova.fecafoot.dto.MatchResponseDTO;
import com.mbemnova.fecafoot.dto.StatistiquesResponseDTO;
import com.mbemnova.fecafoot.entity.Equipe;
import com.mbemnova.fecafoot.entity.Match;
import com.mbemnova.fecafoot.entity.Stade;
import com.mbemnova.fecafoot.entity.StatutMatch;
import com.mbemnova.fecafoot.exception.ConflitMatchException;
import com.mbemnova.fecafoot.exception.RessourceNonTrouveeException;
import com.mbemnova.fecafoot.repository.EquipeRepository;
import com.mbemnova.fecafoot.repository.MatchRepository;
import com.mbemnova.fecafoot.repository.StadeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Contient toute la logique metier liee aux matchs.
 *
 * C'est ici que sont appliquees les trois regles metier essentielles du
 * challenge : une equipe ne joue pas contre elle-meme, un stade ne peut
 * accueillir qu'un seul match actif a la fois, et une equipe ne peut pas
 * jouer deux matchs actifs au meme moment.
 *
 * Ces regles sont verifiees ici, cote serveur, et non dans le controleur ni
 * uniquement cote Angular : n'importe quel appel direct a l'API (par exemple
 * depuis Postman) declenche exactement les memes verifications.
 */
@Service
@RequiredArgsConstructor
public class MatchService {

    private final MatchRepository matchRepository;
    private final EquipeRepository equipeRepository;
    private final StadeRepository stadeRepository;

    @Transactional
    public MatchResponseDTO creerMatch(MatchRequestDTO donnees) {
        Equipe equipeDomicile = trouverEquipeOuLeverErreur(donnees.getEquipeDomicileId());
        Equipe equipeExterieur = trouverEquipeOuLeverErreur(donnees.getEquipeExterieurId());
        Stade stade = trouverStadeOuLeverErreur(donnees.getStadeId());

        // Aucun match existant a exclure puisqu'il s'agit d'une creation
        verifierReglesMetier(equipeDomicile, equipeExterieur, stade, donnees, null);

        Match nouveauMatch = new Match();
        nouveauMatch.setEquipeDomicile(equipeDomicile);
        nouveauMatch.setEquipeExterieur(equipeExterieur);
        nouveauMatch.setStade(stade);
        nouveauMatch.setDate(donnees.getDate());
        nouveauMatch.setHeure(donnees.getHeure());
        nouveauMatch.setStatut(StatutMatch.CONFIRME);

        Match matchEnregistre = matchRepository.save(nouveauMatch);
        return versDto(matchEnregistre);
    }

    @Transactional(readOnly = true)
    public List<MatchResponseDTO> listerTousLesMatchs() {
        return matchRepository.findAll()
                .stream()
                .map(this::versDto)
                .toList();
    }

    @Transactional
    public MatchResponseDTO modifierMatch(Long id, MatchRequestDTO donnees) {
        Match matchExistant = trouverMatchOuLeverErreur(id);
        Equipe equipeDomicile = trouverEquipeOuLeverErreur(donnees.getEquipeDomicileId());
        Equipe equipeExterieur = trouverEquipeOuLeverErreur(donnees.getEquipeExterieurId());
        Stade stade = trouverStadeOuLeverErreur(donnees.getStadeId());

        // On exclut le match lui-meme de la verification des conflits,
        // sinon il entrerait toujours en conflit avec sa propre ancienne version.
        verifierReglesMetier(equipeDomicile, equipeExterieur, stade, donnees, matchExistant.getId());

        matchExistant.setEquipeDomicile(equipeDomicile);
        matchExistant.setEquipeExterieur(equipeExterieur);
        matchExistant.setStade(stade);
        matchExistant.setDate(donnees.getDate());
        matchExistant.setHeure(donnees.getHeure());

        Match matchMisAJour = matchRepository.save(matchExistant);
        return versDto(matchMisAJour);
    }

    /**
     * Annule un match : son statut passe a ANNULE, mais l'enregistrement
     * n'est jamais supprime. Il reste consultable dans l'historique et
     * continue de compter dans les statistiques. Son stade et ses deux
     * equipes redeviennent immediatement disponibles pour ce creneau.
     */
    @Transactional
    public MatchResponseDTO annulerMatch(Long id) {
        Match match = trouverMatchOuLeverErreur(id);
        match.setStatut(StatutMatch.ANNULE);
        Match matchAnnule = matchRepository.save(match);
        return versDto(matchAnnule);
    }

    @Transactional(readOnly = true)
    public StatistiquesResponseDTO calculerStatistiques() {
        long nombreEquipes = equipeRepository.count();
        long nombreStades = stadeRepository.count();
        long nombreMatchsTotal = matchRepository.count();
        long nombreMatchsAnnules = matchRepository.countByStatut(StatutMatch.ANNULE);

        return new StatistiquesResponseDTO(nombreEquipes, nombreStades, nombreMatchsTotal, nombreMatchsAnnules);
    }

    // ------------------------------------------------------------------
    // Verification des trois regles metier
    // ------------------------------------------------------------------

    private void verifierReglesMetier(Equipe equipeDomicile, Equipe equipeExterieur, Stade stade,
                                       MatchRequestDTO donnees, Long matchIdAExclure) {

        // Regle 1 : une equipe ne joue pas contre elle-meme
        if (equipeDomicile.getId().equals(equipeExterieur.getId())) {
            throw new ConflitMatchException("Une equipe ne peut pas jouer contre elle-meme");
        }

        // Regle 2 : conflit de stade -> un stade ne peut accueillir qu'un seul match actif
        // a une date et une heure donnees
        boolean stadeDejaOccupe = matchRepository.trouverConflitStade(
                stade.getId(), donnees.getDate(), donnees.getHeure(), StatutMatch.CONFIRME, matchIdAExclure
        ).isPresent();

        if (stadeDejaOccupe) {
            throw new ConflitMatchException(
                    "Le stade " + stade.getNom() + " accueille deja un match confirme a cette date et cette heure"
            );
        }

        // Regle 3 : conflit d'equipe -> une equipe ne peut pas jouer deux matchs actifs
        // au meme moment, qu'elle soit a domicile ou a l'exterieur
        verifierDisponibiliteEquipe(equipeDomicile, donnees, matchIdAExclure);
        verifierDisponibiliteEquipe(equipeExterieur, donnees, matchIdAExclure);
    }

    private void verifierDisponibiliteEquipe(Equipe equipe, MatchRequestDTO donnees, Long matchIdAExclure) {
        List<Match> conflits = matchRepository.trouverConflitsEquipe(
                equipe.getId(), donnees.getDate(), donnees.getHeure(), StatutMatch.CONFIRME, matchIdAExclure
        );

        if (!conflits.isEmpty()) {
            throw new ConflitMatchException(
                    "L'equipe " + equipe.getNom() + " a deja un match confirme a cette date et cette heure"
            );
        }
    }

    // ------------------------------------------------------------------
    // Methodes utilitaires internes
    // ------------------------------------------------------------------

    private Match trouverMatchOuLeverErreur(Long id) {
        return matchRepository.findById(id)
                .orElseThrow(() -> new RessourceNonTrouveeException("Aucun match trouve avec l'id " + id));
    }

    private Equipe trouverEquipeOuLeverErreur(Long id) {
        return equipeRepository.findById(id)
                .orElseThrow(() -> new RessourceNonTrouveeException("Aucune equipe trouvee avec l'id " + id));
    }

    private Stade trouverStadeOuLeverErreur(Long id) {
        return stadeRepository.findById(id)
                .orElseThrow(() -> new RessourceNonTrouveeException("Aucun stade trouve avec l'id " + id));
    }

    private MatchResponseDTO versDto(Match match) {
        return new MatchResponseDTO(
                match.getId(),
                match.getEquipeDomicile().getId(),
                match.getEquipeDomicile().getNom(),
                match.getEquipeExterieur().getId(),
                match.getEquipeExterieur().getNom(),
                match.getStade().getId(),
                match.getStade().getNom(),
                match.getStade().getLocalisation(),
                match.getDate(),
                match.getHeure(),
                match.getStatut(),
                match.getDateCreation(),
                match.getDateDerniereModification()
        );
    }
}
