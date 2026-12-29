package com.curetrace.cure_trace_backend.service;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.curetrace.cure_trace_backend.dto.response.CpicDiplotypeResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CpicApiService {

    private final RestClient cpicRestClient;

    public String determinePhenotype(String geneName, String diplotype) {

        try {
            List<CpicDiplotypeResponse> responses = cpicRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/diplotype")
                            .queryParam("genesymbol", "eq.{gene}")
                            .queryParam("diplotype", "eq.{diplotype}")
                            .queryParam("select",
                                    "genesymbol,diplotype,generesult")
                            .build(geneName.trim(), diplotype.trim()))
                    .retrieve()
                    .body(new ParameterizedTypeReference<
                            List<CpicDiplotypeResponse>>() {});
                            System.out.println("Calling CPIC API...");
System.out.println("Gene: " + geneName);
System.out.println("Diplotype: " + diplotype);

            if (responses == null || responses.isEmpty()) {
                throw new IllegalArgumentException(
                        "No CPIC phenotype mapping found for "
                                + geneName + " " + diplotype);
            }

            String phenotype = responses.get(0).getGeneResult();

            if (phenotype == null
                    || phenotype.isBlank()
                    || phenotype.equalsIgnoreCase("Unknown")) {

                throw new IllegalArgumentException(
                        "CPIC could not determine the phenotype");
            }

            return phenotype;

        } catch (RestClientException exception) {

            throw new IllegalStateException(
                    "Unable to communicate with CPIC API",
                    exception);
        }
    }
}