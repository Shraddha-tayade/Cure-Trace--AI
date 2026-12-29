package com.curetrace.cure_trace_backend.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.curetrace.cure_trace_backend.entity.PhenotypeSource;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class GeneticVariantResponse {

    private UUID id;
    private UUID geneticProfileId;
    private String geneName;
    private String variant;
    private String genotype;
    private String diplotype;
    private String phenotype;
    private String systemPhenotype;
    private PhenotypeSource phenotypeSource;
    private boolean phenotypeReviewed;
    private String functionDescription;
    private LocalDateTime createdAt;

}