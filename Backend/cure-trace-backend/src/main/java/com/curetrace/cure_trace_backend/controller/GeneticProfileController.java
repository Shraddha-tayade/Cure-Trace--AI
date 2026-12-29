package com.curetrace.cure_trace_backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.curetrace.cure_trace_backend.dto.request.GeneticProfileRequest;
import com.curetrace.cure_trace_backend.dto.response.GeneticProfileDetailResponse;
import com.curetrace.cure_trace_backend.dto.response.GeneticProfileResponse;
import com.curetrace.cure_trace_backend.service.GeneticProfileService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class GeneticProfileController {

    private final GeneticProfileService geneticProfileService;

    @PostMapping("/patients/{patientId}/genetic-profiles")
    @ResponseStatus(HttpStatus.CREATED)
    public GeneticProfileResponse createProfile(
            @PathVariable UUID patientId,
            @Valid @RequestBody GeneticProfileRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return geneticProfileService.createProfile(
                patientId, request, userDetails);
    }

    @GetMapping("/patients/{patientId}/genetic-profiles")
    public List<GeneticProfileResponse> getProfiles(
            @PathVariable UUID patientId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return geneticProfileService.getProfiles(patientId, userDetails);
    }

    @PutMapping("/genetic-profiles/{profileId}/confirm")
    public ResponseEntity<GeneticProfileResponse> confirmProfile(
            @PathVariable UUID profileId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                geneticProfileService.confirmProfile(
                        profileId, userDetails));
    }

    /**
     * API: GET /api/genetic-profiles/{profileId}
     * Path Parameters:
     * - profileId: UUID of the genetic profile
     */
    @GetMapping("/genetic-profiles/{profileId}")
    public ResponseEntity<GeneticProfileDetailResponse> getProfileById(
            @PathVariable UUID profileId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                geneticProfileService.getProfileById(
                        profileId, userDetails));
    }
}