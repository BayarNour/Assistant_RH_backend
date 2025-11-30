package com.nour.assistantrh.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidatDTO {
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String competences;
    private String resume;
    private String experience;
    private String formation;
    private String posteRecherche;
}