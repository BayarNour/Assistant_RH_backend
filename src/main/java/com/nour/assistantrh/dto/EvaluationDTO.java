package com.nour.assistantrh.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationDTO {
    private Long id;
    private Long candidatId;
    private String candidatNom;
    private Long posteId;
    private String posteTitre;
    private Double scoreCorrespondance;
    private String analyse;
    private String pointsForts;
    private String pointsFaibles;
}