package com.nour.assistantrh.repository;

import com.nour.assistantrh.model.Candidat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CandidatRepository extends JpaRepository<Candidat, Long> {
    List<Candidat> findByCompetencesContainingIgnoreCase(String competence);
    List<Candidat> findByPosteRechercheContainingIgnoreCase(String poste);
}