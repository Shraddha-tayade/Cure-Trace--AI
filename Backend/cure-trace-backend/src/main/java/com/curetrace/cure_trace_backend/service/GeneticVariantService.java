package com.curetrace.cure_trace_backend.service;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.curetrace.cure_trace_backend.dto.request.GeneticVariantRequest;
import com.curetrace.cure_trace_backend.dto.response.GeneticVariantResponse;
import com.curetrace.cure_trace_backend.entity.GeneticVariant;
import com.curetrace.cure_trace_backend.entity.PatientGeneticProfile;
import com.curetrace.cure_trace_backend.entity.PhenotypeSource;
import com.curetrace.cure_trace_backend.entity.ProfileStatus;
import com.curetrace.cure_trace_backend.entity.User;
import com.curetrace.cure_trace_backend.exception.DuplicateGeneticVariantException;
import com.curetrace.cure_trace_backend.exception.PatientNotFoundException;
import com.curetrace.cure_trace_backend.repository.GeneticVariantRepository;
import com.curetrace.cure_trace_backend.repository.PatientGeneticProfileRepository;
import com.curetrace.cure_trace_backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class GeneticVariantService {

        private final GeneticVariantRepository variantRepository;
        private final PatientGeneticProfileRepository profileRepository;
        private final UserRepository userRepository;
        private final CpicApiService cpicApiService;

        public GeneticVariantResponse addVariant(
                        UUID profileId,
                        GeneticVariantRequest request,
                        UserDetails userDetails) {

                // 1. Identify logged-in doctor
                User user = userRepository.findByEmail(userDetails.getUsername())
                                .orElseThrow(() -> new RuntimeException("User not found"));

                // 2. Verify genetic profile ownership
                PatientGeneticProfile profile = getOwnedProfile(profileId, user.getId());

                // 3. Allow adding findings only while profile is pending review
                if (profile.getStatus() != ProfileStatus.PENDING_REVIEW) {
                        throw new IllegalStateException(
                                        "Genetic findings can only be added to pending profiles.");
                }

                // 4. Prevent duplicate genetic findings
                boolean alreadyExists = variantRepository
                                .existsByGeneticProfileIdAndGeneNameIgnoreCaseAndDiplotype(
                                                profileId,
                                                request.getGeneName(),
                                                request.getDiplotype());

                if (alreadyExists) {
                        throw new DuplicateGeneticVariantException(
                                        "This gene and diplotype already exist in this genetic profile.");
                }

                // 5. Create genetic variant
                GeneticVariant variant = new GeneticVariant();

                variant.setGeneticProfile(profile);
                variant.setGeneName(request.getGeneName());
                variant.setVariant(request.getVariant());
                variant.setGenotype(request.getGenotype());
                variant.setDiplotype(request.getDiplotype());
                variant.setFunctionDescription(request.getFunctionDescription());

                // 6. Retrieve system phenotype from CPIC
                if (request.getDiplotype() != null
                                && !request.getDiplotype().isBlank()) {

                        String systemPhenotype = cpicApiService.determinePhenotype(
                                        request.getGeneName(),
                                        request.getDiplotype());

                        variant.setSystemPhenotype(systemPhenotype);
                }

                // 7. Apply doctor's phenotype if provided
                if (request.getPhenotype() != null
                                && !request.getPhenotype().isBlank()) {

                        variant.setPhenotype(request.getPhenotype());
                        variant.setPhenotypeSource(PhenotypeSource.DOCTOR);
                        variant.setPhenotypeReviewed(true);

                } else {

                        // Otherwise use CPIC phenotype
                        variant.setPhenotype(variant.getSystemPhenotype());

                        variant.setPhenotypeSource(
                                        variant.getSystemPhenotype() != null
                                                        ? PhenotypeSource.CPIC
                                                        : null);

                        variant.setPhenotypeReviewed(false);
                }

                // 8. Save and return
                GeneticVariant savedVariant = variantRepository.save(variant);

                return mapToResponse(savedVariant);
        }

        @Transactional(readOnly = true)
        public List<GeneticVariantResponse> getVariants(
                        UUID profileId,
                        UserDetails userDetails) {

                User user = userRepository.findByEmail(userDetails.getUsername())
                                .orElseThrow(() -> new RuntimeException("User not found"));

                getOwnedProfile(profileId, user.getId());

                return variantRepository.findAllByGeneticProfileId(profileId)
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        private PatientGeneticProfile getOwnedProfile(
                        UUID profileId, UUID userId) {

                return profileRepository
                                .findByIdAndPatientCreatedById(profileId, userId)
                                .orElseThrow(() -> new PatientNotFoundException(
                                                "Genetic profile not found"));
        }

        @Transactional
        public GeneticVariantResponse updateVariant(
                        UUID profileId,
                        UUID variantId,
                        GeneticVariantRequest request,
                        UserDetails userDetails) {

                // 1. Identify logged-in doctor
                User user = userRepository.findByEmail(userDetails.getUsername())
                                .orElseThrow(() -> new RuntimeException("User not found"));

                // 2. Verify genetic profile ownership
                PatientGeneticProfile profile = getOwnedProfile(profileId, user.getId());

                // 3. Allow editing only while profile is pending review
                if (profile.getStatus() != ProfileStatus.PENDING_REVIEW) {
                        throw new IllegalStateException(
                                        "Only pending genetic profiles can be edited.");
                }

                // 4. Find existing genetic variant
                GeneticVariant variant = variantRepository
                                .findByIdAndGeneticProfileId(variantId, profileId)
                                .orElseThrow(() -> new RuntimeException("Genetic variant not found."));

                // 5. Check for duplicate gene and diplotype
                boolean duplicateExists = variantRepository
                                .existsByGeneticProfileIdAndGeneNameIgnoreCaseAndDiplotype(
                                                profileId,
                                                request.getGeneName(),
                                                request.getDiplotype());

                boolean sameRecord = variant.getGeneName().equalsIgnoreCase(
                                request.getGeneName())
                                && java.util.Objects.equals(
                                                variant.getDiplotype(),
                                                request.getDiplotype());

                if (duplicateExists && !sameRecord) {
                        throw new DuplicateGeneticVariantException(
                                        "This gene and diplotype already exist in this genetic profile.");
                }

                // 6. Check whether diplotype has changed
                String oldDiplotype = variant.getDiplotype();

                boolean diplotypeChanged = !java.util.Objects.equals(
                                oldDiplotype,
                                request.getDiplotype());

                // 7. Update genetic information
                variant.setGeneName(request.getGeneName());
                variant.setVariant(request.getVariant());
                variant.setGenotype(request.getGenotype());
                variant.setDiplotype(request.getDiplotype());
                variant.setFunctionDescription(request.getFunctionDescription());

                // 8. Recalculate phenotype if diplotype changes
                if (diplotypeChanged) {

                        if (request.getDiplotype() != null
                                        && !request.getDiplotype().isBlank()) {

                                String systemPhenotype = cpicApiService.determinePhenotype(
                                                request.getGeneName(),
                                                request.getDiplotype());

                                variant.setSystemPhenotype(systemPhenotype);

                        } else {
                                variant.setSystemPhenotype(null);
                        }

                        // Reset previous doctor override
                        variant.setPhenotype(variant.getSystemPhenotype());

                        variant.setPhenotypeSource(
                                        variant.getSystemPhenotype() != null
                                                        ? PhenotypeSource.CPIC
                                                        : null);

                        variant.setPhenotypeReviewed(false);
                }

                // 9. Doctor chooses original CPIC interpretation
                if (Boolean.TRUE.equals(request.getUseSystemPhenotype())) {

                        variant.setPhenotype(variant.getSystemPhenotype());

                        variant.setPhenotypeSource(
                                        variant.getSystemPhenotype() != null
                                                        ? PhenotypeSource.CPIC
                                                        : null);

                        variant.setPhenotypeReviewed(false);
                }

                // 10. Doctor overrides phenotype
                else if (request.getPhenotype() != null
                                && !request.getPhenotype().isBlank()) {

                        variant.setPhenotype(request.getPhenotype());
                        variant.setPhenotypeSource(PhenotypeSource.DOCTOR);
                        variant.setPhenotypeReviewed(true);
                }

                // 11. Save and return updated result
                GeneticVariant updatedVariant = variantRepository.save(variant);

                return mapToResponse(updatedVariant);
        }

        private GeneticVariantResponse mapToResponse(
                        GeneticVariant variant) {

                return GeneticVariantResponse.builder()
                                .id(variant.getId())
                                .geneticProfileId(variant.getGeneticProfile().getId())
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
                                .build();
        }
}