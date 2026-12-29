package com.curetrace.cure_trace_backend.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.curetrace.cure_trace_backend.entity.MedicationStatus;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MedicationResponse {

    private UUID id;
    private UUID patientId;

    private String medicationName;
    private String genericName;

    private String dosage;
    private String dosageUnit;
    private String route;
    private String frequency;

    private LocalDate startDate;
    private LocalDate endDate;

    private MedicationStatus status;

    private String notes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}