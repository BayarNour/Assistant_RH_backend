package com.nour.assistantrh.service;

import com.nour.assistantrh.model.Poste;
import com.nour.assistantrh.repository.PosteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PosteService {

    private final PosteRepository posteRepository;

    public Poste createPoste(Poste poste) {
        log.info("Création nouveau poste: {}", poste.getTitre());
        return posteRepository.save(poste);
    }

    public List<Poste> getAllPostes() {
        return posteRepository.findAll();
    }

    public Optional<Poste> getPosteById(Long id) {
        return posteRepository.findById(id);
    }

    public Poste updatePoste(Long id, Poste posteDetails) {
        Poste poste = posteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Poste non trouvé"));

        poste.setTitre(posteDetails.getTitre());
        poste.setDescription(posteDetails.getDescription());
        poste.setCompetencesRequises(posteDetails.getCompetencesRequises());
        poste.setExperienceRequise(posteDetails.getExperienceRequise());
        poste.setTypeContrat(posteDetails.getTypeContrat());
        poste.setLocalisation(posteDetails.getLocalisation());

        return posteRepository.save(poste);
    }

    public void deletePoste(Long id) {
        posteRepository.deleteById(id);
    }
}