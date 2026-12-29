package com.curetrace.cure_trace_backend.service;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.curetrace.cure_trace_backend.dto.request.PatientRequest;
import com.curetrace.cure_trace_backend.dto.response.PatientResponse;
import com.curetrace.cure_trace_backend.entity.Patient;
import com.curetrace.cure_trace_backend.entity.User;
import com.curetrace.cure_trace_backend.exception.PatientNotFoundException;
import com.curetrace.cure_trace_backend.repository.PatientRepository;
import com.curetrace.cure_trace_backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    // Create patient
    public PatientResponse createPatient(
            PatientRequest request,
            UserDetails userDetails) {

        User user = getUser(userDetails);

        Patient patient = new Patient();

        patient.setFullName(request.getFullName());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setSexAtBirth(request.getSexAtBirth());
        patient.setCreatedBy(user);

        return mapToResponse(patientRepository.save(patient));
    }

    // Get all patients belonging to logged-in user
    @Transactional(readOnly = true)
    public List<PatientResponse> getAllPatients(UserDetails userDetails) {

        User user = getUser(userDetails);

        return patientRepository.findAllByCreatedById(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get patient by ID
    @Transactional(readOnly = true)
    public PatientResponse getPatientById(
            UUID patientId,
            UserDetails userDetails) {

        User user = getUser(userDetails);

        Patient patient = getPatient(patientId, user.getId());

        return mapToResponse(patient);
    }

    // Update patient
    public PatientResponse updatePatient(
            UUID patientId,
            PatientRequest request,
            UserDetails userDetails) {

        User user = getUser(userDetails);

        Patient patient = getPatient(patientId, user.getId());

        patient.setFullName(request.getFullName());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setSexAtBirth(request.getSexAtBirth());

        return mapToResponse(patientRepository.save(patient));
    }

    // Delete patient
    public void deletePatient(
            UUID patientId,
            UserDetails userDetails) {

        User user = getUser(userDetails);

        Patient patient = getPatient(patientId, user.getId());

        patientRepository.delete(patient);
    }

    // Find logged-in user
    private User getUser(UserDetails userDetails) {

        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() ->
                        new RuntimeException("Authenticated user not found"));
    }

    // Find patient only if it belongs to logged-in user
    private Patient getPatient(UUID patientId, UUID userId) {

        return patientRepository.findByIdAndCreatedById(patientId, userId)
                .orElseThrow(() ->
                        new PatientNotFoundException("Patient not found"));
    }

    // Convert entity to response DTO
    private PatientResponse mapToResponse(Patient patient) {

        return PatientResponse.builder()
                .id(patient.getId())
                .fullName(patient.getFullName())
                .dateOfBirth(patient.getDateOfBirth())
                .sexAtBirth(patient.getSexAtBirth())
                .createdAt(patient.getCreatedAt())
                .updatedAt(patient.getUpdatedAt())
                .build();
    }
}