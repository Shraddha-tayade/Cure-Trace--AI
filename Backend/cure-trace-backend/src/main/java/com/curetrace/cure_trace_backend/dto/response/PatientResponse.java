package com.curetrace.cure_trace_backend.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PatientResponse {

    private UUID id;
    private String fullName;
    private LocalDate dateOfBirth;
    private String sexAtBirth;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}