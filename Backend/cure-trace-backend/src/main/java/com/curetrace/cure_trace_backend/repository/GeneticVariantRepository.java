package com.curetrace.cure_trace_backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.curetrace.cure_trace_backend.entity.GeneticVariant;

public interface GeneticVariantRepository
        extends JpaRepository<GeneticVariant, UUID> {

    List<GeneticVariant> findAllByGeneticProfileId(UUID profileId);

    boolean existsByGeneticProfileIdAndGeneNameIgnoreCaseAndDiplotype(
        UUID profileId,
        String geneName,
        String diplotype
);

Optional<GeneticVariant> findByIdAndGeneticProfileId(
        UUID variantId,
        UUID profileId
);

boolean existsByGeneticProfileId(UUID profileId);
}