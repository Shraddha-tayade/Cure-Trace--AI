package com.curetrace.cure_trace_backend.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class CpicDiplotypeResponse {

    @JsonProperty("genesymbol")
    private String geneSymbol;

    @JsonProperty("diplotype")
    private String diplotype;

    @JsonProperty("generesult")
    private String geneResult;
}