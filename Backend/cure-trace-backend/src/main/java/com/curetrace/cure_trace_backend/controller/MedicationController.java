package com.curetrace.cure_trace_backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.curetrace.cure_trace_backend.dto.request.MedicationRequest;
import com.curetrace.cure_trace_backend.dto.response.MedicationResponse;
import com.curetrace.cure_trace_backend.service.MedicationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/patients/{patientId}/medications")
@RequiredArgsConstructor
public class MedicationController {

    private final MedicationService medicationService;

    /**
     * API: POST /api/patients/{patientId}/medications
     * Path Parameters:
     * - patientId: UUID of the patient
     */
    @PostMapping
    public ResponseEntity<MedicationResponse> addMedication(
            @PathVariable UUID patientId,
            @Valid @RequestBody MedicationRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(medicationService.addMedication(
                        patientId, request, userDetails));
    }

    /**
     * API: GET /api/patients/{patientId}/medications
     * Path Parameters:
     * - patientId: UUID of the patient
     */
    @GetMapping
    public ResponseEntity<List<MedicationResponse>> getMedications(
            @PathVariable UUID patientId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                medicationService.getMedications(
                        patientId, userDetails));
    }

    /**
     * API: GET /api/patients/{patientId}/medications/{medicationId}
     * Path Parameters:
     * - patientId: UUID of the patient
     * - medicationId: UUID of the medication
     */
    @GetMapping("/{medicationId}")
    public ResponseEntity<MedicationResponse> getMedicationById(
            @PathVariable UUID patientId,
            @PathVariable UUID medicationId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                medicationService.getMedicationById(
                        patientId, medicationId, userDetails));
    }

    /**
     * API: PUT /api/patients/{patientId}/medications/{medicationId}
     * Path Parameters:
     * - patientId: UUID of the patient
     * - medicationId: UUID of the medication
     */
    @PutMapping("/{medicationId}")
    public ResponseEntity<MedicationResponse> updateMedication(
            @PathVariable UUID patientId,
            @PathVariable UUID medicationId,
            @Valid @RequestBody MedicationRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                medicationService.updateMedication(
                        patientId, medicationId, request, userDetails));
    }

    /**
     * API: DELETE /api/patients/{patientId}/medications/{medicationId}
     * Path Parameters:
     * - patientId: UUID of the patient
     * - medicationId: UUID of the medication
     */
    @DeleteMapping("/{medicationId}")
    public ResponseEntity<Void> deleteMedication(
            @PathVariable UUID patientId,
            @PathVariable UUID medicationId,
            @AuthenticationPrincipal UserDetails userDetails) {

        medicationService.deleteMedication(
                patientId, medicationId, userDetails);

        return ResponseEntity.noContent().build();
    }
}