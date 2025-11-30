package com.nour.assistantrh.service;

import com.nour.assistantrh.model.Candidat;
import com.nour.assistantrh.repository.CandidatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CandidatService {

    private final CandidatRepository candidatRepository;

    public Candidat createCandidat(Candidat candidat) {
        log.info("Création nouveau candidat: {} {}",
                candidat.getNom(), candidat.getPrenom());
        return candidatRepository.save(candidat);
    }

    public List<Candidat> getAllCandidats() {
        return candidatRepository.findAll();
    }

    public Optional<Candidat> getCandidatById(Long id) {
        return candidatRepository.findById(id);
    }

    public List<Candidat> searchByCompetence(String competence) {
        return candidatRepository.findByCompetencesContainingIgnoreCase(competence);
    }

    public List<Candidat> searchByPoste(String poste) {
        return candidatRepository.findByPosteRechercheContainingIgnoreCase(poste);
    }

    public Candidat updateCandidat(Long id, Candidat candidatDetails) {
        Candidat candidat = candidatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Candidat non trouvé"));

        candidat.setNom(candidatDetails.getNom());
        candidat.setPrenom(candidatDetails.getPrenom());
        candidat.setEmail(candidatDetails.getEmail());
        candidat.setTelephone(candidatDetails.getTelephone());
        candidat.setCompetences(candidatDetails.getCompetences());
        candidat.setExperience(candidatDetails.getExperience());
        candidat.setFormation(candidatDetails.getFormation());
        candidat.setPosteRecherche(candidatDetails.getPosteRecherche());

        return candidatRepository.save(candidat);
    }

    public void deleteCandidat(Long id) {
        candidatRepository.deleteById(id);
    }
}