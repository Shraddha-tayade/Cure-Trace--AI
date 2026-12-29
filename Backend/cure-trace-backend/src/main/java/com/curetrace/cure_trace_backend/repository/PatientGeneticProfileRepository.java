package com.curetrace.cure_trace_backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.curetrace.cure_trace_backend.entity.PatientGeneticProfile;

public interface PatientGeneticProfileRepository
        extends JpaRepository<PatientGeneticProfile, UUID> {

    List<PatientGeneticProfile> findAllByPatientIdAndPatientCreatedById(
            UUID patientId, UUID userId);

    Optional<PatientGeneticProfile> findByIdAndPatientCreatedById(
            UUID profileId, UUID userId);
}
