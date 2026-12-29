package com.curetrace.cure_trace_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GeneticVariantRequest {

    @NotBlank(message = "Gene name is required")
    @Size(max = 100)
    private String geneName;

    private String variant;

    private String genotype;

    private String diplotype;

    private String functionDescription;

    private String phenotype;

    private Boolean useSystemPhenotype = false;
}