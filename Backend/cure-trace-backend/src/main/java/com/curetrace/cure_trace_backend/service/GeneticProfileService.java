package com.curetrace.cure_trace_backend.service;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.curetrace.cure_trace_backend.dto.request.GeneticProfileRequest;
import com.curetrace.cure_trace_backend.dto.response.GeneticProfileDetailResponse;
import com.curetrace.cure_trace_backend.dto.response.GeneticProfileResponse;
import com.curetrace.cure_trace_backend.dto.response.GeneticVariantResponse;
import com.curetrace.cure_trace_backend.entity.*;
import com.curetrace.cure_trace_backend.exception.PatientNotFoundException;
import com.curetrace.cure_trace_backend.repository.*;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class GeneticProfileService {

        private final PatientRepository patientRepository;
        private final UserRepository userRepository;
        private final PatientGeneticProfileRepository profileRepository;
        private final GeneticVariantRepository variantRepository;

        public GeneticProfileResponse createProfile(
                        UUID patientId,
                        GeneticProfileRequest request,
                        UserDetails userDetails) {

                User user = userRepository.findByEmail(userDetails.getUsername())
                                .orElseThrow(() -> new RuntimeException("User not found"));

                Patient patient = patientRepository
                                .findByIdAndCreatedById(patientId, user.getId())
                                .orElseThrow(() -> new PatientNotFoundException("Patient not found"));

                PatientGeneticProfile profile = new PatientGeneticProfile();
                profile.setPatient(patient);
                profile.setTestName(request.getTestName());
                profile.setLaboratoryName(request.getLaboratoryName());
                profile.setTestDate(request.getTestDate());
                profile.setSource(GeneticDataSource.MANUAL);
                profile.setStatus(ProfileStatus.PENDING_REVIEW);

                return mapToResponse(profileRepository.save(profile));
        }

        @Transactional(readOnly = true)
        public List<GeneticProfileResponse> getProfiles(
                        UUID patientId,
                        UserDetails userDetails) {

                User user = userRepository.findByEmail(userDetails.getUsername())
                                .orElseThrow(() -> new RuntimeException("User not found"));

                if (!patientRepository.existsByIdAndCreatedById(patientId, user.getId())) {
                        throw new PatientNotFoundException("Patient not found");
                }

                return profileRepository
                                .findAllByPatientIdAndPatientCreatedById(patientId, user.getId())
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        @Transactional
        public GeneticProfileResponse confirmProfile(
                        UUID profileId,
                        UserDetails userDetails) {

                User user = userRepository.findByEmail(userDetails.getUsername())
                                .orElseThrow(() -> new RuntimeException("User not found"));

                PatientGeneticProfile profile = profileRepository.findByIdAndPatientCreatedById(
                                profileId, user.getId())
                                .orElseThrow(() -> new PatientNotFoundException(
                                                "Genetic profile not found"));

                if (profile.getStatus() != ProfileStatus.PENDING_REVIEW) {
                        throw new IllegalStateException(
                                        "Only pending profiles can be confirmed.");
                }

                boolean hasVariants = variantRepository.existsByGeneticProfileId(profileId);

                if (!hasVariants) {
                        throw new IllegalStateException(
                                        "Add at least one genetic finding before confirming the profile.");
                }

                profile.setStatus(ProfileStatus.CONFIRMED);

                return mapToResponse(profileRepository.save(profile));
        }

        @Transactional(readOnly = true)
        public GeneticProfileDetailResponse getProfileById(
                        UUID profileId,
                        UserDetails userDetails) {

                // 1. Identify logged-in doctor
                User user = userRepository.findByEmail(userDetails.getUsername())
                                .orElseThrow(() -> new RuntimeException("User not found"));

                // 2. Verify profile ownership
                PatientGeneticProfile profile = profileRepository.findByIdAndPatientCreatedById(
                                profileId, user.getId())
                                .orElseThrow(() -> new PatientNotFoundException(
                                                "Genetic profile not found"));

                // 3. Retrieve all genetic variants
                List<GeneticVariantResponse> variants = variantRepository.findAllByGeneticProfileId(profileId)
                                .stream()
                                .map(variant -> GeneticVariantResponse.builder()
                                                .id(variant.getId())
                                                .geneticProfileId(profileId)
                                                .geneName(variant.getGeneName())
                                                .variant(variant.getVariant())
                                                .genotype(variant.getGenotype())
                                                .diplotype(variant.getDiplotype())
                                                .phenotype(variant.getPhenotype())
                                                .systemPhenotype(variant.getSystemPhenotype())
                                                .phenotypeSource(variant.getPhenotypeSource())
                                                .phenotypeReviewed(variant.isPhenotypeReviewed())
                                                .functionDescription(variant.getFunctionDescription())
                                                .createdAt(variant.getCreatedAt())
                                                .build())
                                .toList();

                // 4. Build complete profile response
                return GeneticProfileDetailResponse.builder()
                                .id(profile.getId())
                                .patientId(profile.getPatient().getId())
                                .testName(profile.getTestName())
                                .laboratoryName(profile.getLaboratoryName())
                                .testDate(profile.getTestDate())
                                .source(profile.getSource())
                                .status(profile.getStatus())
                                .createdAt(profile.getCreatedAt())
                                .variants(variants)
                                .build();
        }

        private GeneticProfileResponse mapToResponse(PatientGeneticProfile profile) {
                return GeneticProfileResponse.builder()
                                .id(profile.getId())
                                .patientId(profile.getPatient().getId())
                                .testName(profile.getTestName())
                                .laboratoryName(profile.getLaboratoryName())
                                .testDate(profile.getTestDate())
                                .source(profile.getSource())
                                .status(profile.getStatus())
                                .createdAt(profile.getCreatedAt())
                                .build();
        }
}