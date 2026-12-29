package com.curetrace.cure_trace_backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.curetrace.cure_trace_backend.dto.request.GeneticVariantRequest;
import com.curetrace.cure_trace_backend.dto.response.GeneticVariantResponse;
import com.curetrace.cure_trace_backend.service.GeneticVariantService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/genetic-profiles/{profileId}/variants") // use gentic profile id
@RequiredArgsConstructor
public class GeneticVariantController {

    private final GeneticVariantService geneticVariantService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GeneticVariantResponse addVariant(
            @PathVariable UUID profileId,
            @Valid @RequestBody GeneticVariantRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return geneticVariantService.addVariant(
                profileId, request, userDetails);
    }

    @GetMapping
    public List<GeneticVariantResponse> getVariants(
            @PathVariable UUID profileId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return geneticVariantService.getVariants(profileId, userDetails);
    }

    @PutMapping("/{variantId}")
    public ResponseEntity<GeneticVariantResponse> updateVariant(
            @PathVariable UUID profileId,
            @PathVariable UUID variantId,
            @Valid @RequestBody GeneticVariantRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                geneticVariantService.updateVariant(
                        profileId, variantId, request, userDetails));
    }

    
}