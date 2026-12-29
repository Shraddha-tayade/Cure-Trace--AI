package com.curetrace.cure_trace_backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.curetrace.cure_trace_backend.entity.Medication;

public interface MedicationRepository
        extends JpaRepository<Medication, UUID> {

    List<Medication> findAllByPatientIdAndPatientCreatedById(
            UUID patientId, UUID userId);

    Optional<Medication> findByIdAndPatientIdAndPatientCreatedById(
            UUID medicationId, UUID patientId, UUID userId);
}