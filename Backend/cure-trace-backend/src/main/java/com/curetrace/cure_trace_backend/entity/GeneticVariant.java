package com.curetrace.cure_trace_backend.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "genetic_variants")
@Getter
@Setter
@NoArgsConstructor
public class GeneticVariant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "genetic_profile_id", nullable = false)
    private PatientGeneticProfile geneticProfile;

    @Column(nullable = false)
    private String geneName;

    private String variant;

    private String genotype;

    private String diplotype;

    private String phenotype;

    private String functionDescription;

    private LocalDateTime createdAt;

    @Column(name = "system_phenotype")
    private String systemPhenotype;

    @Enumerated(EnumType.STRING)
    @Column(name = "phenotype_source")
    private PhenotypeSource phenotypeSource;

    @Column(name = "phenotype_reviewed")
    private boolean phenotypeReviewed = false;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}