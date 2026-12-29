package com.curetrace.cure_trace_backend.dto.request;

import java.time.LocalDate;

import com.curetrace.cure_trace_backend.entity.MedicationStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MedicationRequest {

    @NotBlank(message = "Medication name is required")
    @Size(max = 150)
    private String medicationName;

    @Size(max = 150)
    private String genericName;

    @Size(max = 50)
    private String dosage;

    @Size(max = 30)
    private String dosageUnit;

    @Size(max = 50)
    private String route;

    @Size(max = 100)
    private String frequency;

    private LocalDate startDate;

    private LocalDate endDate;

    private MedicationStatus status;

    @Size(max = 1000)
    private String notes;
}