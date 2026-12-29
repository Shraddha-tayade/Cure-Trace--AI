package com.curetrace.cure_trace_backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.curetrace.cure_trace_backend.entity.Patient;

public interface PatientRepository extends JpaRepository<Patient, UUID> {

    List<Patient> findAllByCreatedById(UUID userId); //Get patients belonging to a particular doctor

    Optional<Patient> findByIdAndCreatedById(UUID patientId, UUID userId); //Get a patient by ID and doctor ID

    boolean existsByIdAndCreatedById(UUID patientId, UUID userId); //Check whether a patient belongs to that doctor

    
}
