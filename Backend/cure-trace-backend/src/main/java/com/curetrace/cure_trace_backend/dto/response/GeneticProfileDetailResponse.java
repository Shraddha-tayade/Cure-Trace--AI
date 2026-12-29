package com.curetrace.cure_trace_backend.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.curetrace.cure_trace_backend.entity.GeneticDataSource;
import com.curetrace.cure_trace_backend.entity.ProfileStatus;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class GeneticProfileDetailResponse {

    private UUID id;
    private UUID patientId;

    private String testName;
    private String laboratoryName;
    private LocalDate testDate;

    private GeneticDataSource source;
    private ProfileStatus status;

    private LocalDateTime createdAt;

    private List<GeneticVariantResponse> variants;
}