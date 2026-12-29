package com.curetrace.cure_trace_backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.curetrace.cure_trace_backend.dto.request.PatientRequest;
import com.curetrace.cure_trace_backend.dto.response.PatientResponse;
import com.curetrace.cure_trace_backend.service.PatientService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    // Create patient
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatientResponse createPatient(
            @Valid @RequestBody PatientRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return patientService.createPatient(request, userDetails);
    }

    // Get all patients
    @GetMapping
    public List<PatientResponse> getAllPatients(
            @AuthenticationPrincipal UserDetails userDetails) {

        return patientService.getAllPatients(userDetails);
    }

    // Get patient by ID
    @GetMapping("/{id}")
    public PatientResponse getPatientById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserDetails userDetails) {

        return patientService.getPatientById(id, userDetails);
    }

    // Update patient
    @PutMapping("/{id}")
    public PatientResponse updatePatient(
            @PathVariable UUID id,
            @Valid @RequestBody PatientRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return patientService.updatePatient(id, request, userDetails);
    }

    // Delete patient
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePatient(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserDetails userDetails) {

        patientService.deletePatient(id, userDetails);
    }
}