package com.curetrace.cure_trace_backend.service;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.curetrace.cure_trace_backend.dto.request.MedicationRequest;
import com.curetrace.cure_trace_backend.dto.response.MedicationResponse;
import com.curetrace.cure_trace_backend.entity.*;
import com.curetrace.cure_trace_backend.exception.MedicationNotFoundException;
import com.curetrace.cure_trace_backend.exception.PatientNotFoundException;
import com.curetrace.cure_trace_backend.repository.*;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class MedicationService {

    private final MedicationRepository medicationRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    // Add medication
    public MedicationResponse addMedication(
            UUID patientId,
            MedicationRequest request,
            UserDetails userDetails) {

        User user = getUser(userDetails);

        Patient patient = patientRepository
                .findByIdAndCreatedById(patientId, user.getId())
                .orElseThrow(() ->
                        new PatientNotFoundException("Patient not found"));

        validateDates(request.getStartDate(), request.getEndDate());

        Medication medication = new Medication();

        medication.setPatient(patient);
        medication.setMedicationName(request.getMedicationName());
        medication.setGenericName(request.getGenericName());
        medication.setDosage(request.getDosage());
        medication.setDosageUnit(request.getDosageUnit());
        medication.setRoute(request.getRoute());
        medication.setFrequency(request.getFrequency());
        medication.setStartDate(request.getStartDate());
        medication.setEndDate(request.getEndDate());
        medication.setNotes(request.getNotes());

        medication.setStatus(
                request.getStatus() != null
                        ? request.getStatus()
                        : MedicationStatus.ACTIVE);

        return mapToResponse(
                medicationRepository.save(medication));
    }

    // Get all medications of a patient
    @Transactional(readOnly = true)
    public List<MedicationResponse> getMedications(
            UUID patientId,
            UserDetails userDetails) {

        User user = getUser(userDetails);

        verifyPatientOwnership(patientId, user.getId());

        return medicationRepository
                .findAllByPatientIdAndPatientCreatedById(
                        patientId, user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get one medication
    @Transactional(readOnly = true)
    public MedicationResponse getMedicationById(
            UUID patientId,
            UUID medicationId,
            UserDetails userDetails) {

        User user = getUser(userDetails);

        Medication medication = getOwnedMedication(
                patientId, medicationId, user.getId());

        return mapToResponse(medication);
    }

    // Update medication
    public MedicationResponse updateMedication(
            UUID patientId,
            UUID medicationId,
            MedicationRequest request,
            UserDetails userDetails) {

        User user = getUser(userDetails);

        Medication medication = getOwnedMedication(
                patientId, medicationId, user.getId());

        validateDates(request.getStartDate(), request.getEndDate());

        medication.setMedicationName(request.getMedicationName());
        medication.setGenericName(request.getGenericName());
        medication.setDosage(request.getDosage());
        medication.setDosageUnit(request.getDosageUnit());
        medication.setRoute(request.getRoute());
        medication.setFrequency(request.getFrequency());
        medication.setStartDate(request.getStartDate());
        medication.setEndDate(request.getEndDate());
        medication.setNotes(request.getNotes());

        if (request.getStatus() != null) {
            medication.setStatus(request.getStatus());
        }

        return mapToResponse(
                medicationRepository.save(medication));
    }

    // Delete medication
    public void deleteMedication(
            UUID patientId,
            UUID medicationId,
            UserDetails userDetails) {

        User user = getUser(userDetails);

        Medication medication = getOwnedMedication(
                patientId, medicationId, user.getId());

        medicationRepository.delete(medication);
    }

    // Get logged-in user
    private User getUser(UserDetails userDetails) {

        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // Verify patient ownership
    private void verifyPatientOwnership(
            UUID patientId, UUID userId) {

        if (!patientRepository.existsByIdAndCreatedById(
                patientId, userId)) {

            throw new PatientNotFoundException("Patient not found");
        }
    }

    // Find medication belonging to the doctor's patient
    private Medication getOwnedMedication(
            UUID patientId,
            UUID medicationId,
            UUID userId) {

        return medicationRepository
                .findByIdAndPatientIdAndPatientCreatedById(
                        medicationId, patientId, userId)
                .orElseThrow(() ->
                        new MedicationNotFoundException(
                                "Medication not found"));
    }

    // Validate medication dates
    private void validateDates(
            java.time.LocalDate startDate,
            java.time.LocalDate endDate) {

        if (startDate != null && endDate != null
                && endDate.isBefore(startDate)) {

            throw new IllegalArgumentException(
                    "End date cannot be before start date.");
        }
    }

    // Convert entity to response DTO
    private MedicationResponse mapToResponse(
            Medication medication) {

        return MedicationResponse.builder()
                .id(medication.getId())
                .patientId(medication.getPatient().getId())
                .medicationName(medication.getMedicationName())
                .genericName(medication.getGenericName())
                .dosage(medication.getDosage())
                .dosageUnit(medication.getDosageUnit())
                .route(medication.getRoute())
                .frequency(medication.getFrequency())
                .startDate(medication.getStartDate())
                .endDate(medication.getEndDate())
                .status(medication.getStatus())
                .notes(medication.getNotes())
                .createdAt(medication.getCreatedAt())
                .updatedAt(medication.getUpdatedAt())
                .build();
    }
}