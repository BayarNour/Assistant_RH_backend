package com.nour.assistantrh.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "candidat_id")
    private Candidat candidat;

    @ManyToOne
    @JoinColumn(name = "poste_id")
    private Poste poste;

    private Double scoreCorrespondance;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String analyse;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String pointsForts;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String pointsFaibles;

    private LocalDateTime dateEvaluation;

    @PrePersist
    protected void onCreate() {
        dateEvaluation = LocalDateTime.now();
    }
}