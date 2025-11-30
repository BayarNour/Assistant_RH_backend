package com.nour.assistantrh.repository;

import com.nour.assistantrh.model.Evaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {
    List<Evaluation> findByCandidatId(Long candidatId);
    List<Evaluation> findByPosteId(Long posteId);
}
