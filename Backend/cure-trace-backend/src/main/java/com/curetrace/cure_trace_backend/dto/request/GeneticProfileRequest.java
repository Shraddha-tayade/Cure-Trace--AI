package com.curetrace.cure_trace_backend.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GeneticProfileRequest {

    @NotBlank(message = "Test name is required")
    @Size(max = 100)
    private String testName;

    @Size(max = 100)
    private String laboratoryName;

    @PastOrPresent(message = "Test date cannot be in the future")
    private LocalDate testDate;
}