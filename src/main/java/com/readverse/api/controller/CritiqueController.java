package com.readverse.api.controller;

import com.readverse.api.payload.CritiqueResponse;
import com.readverse.api.payload.CritiqueSubmissionRequest;
import com.readverse.api.payload.CritiqueUpdateRequest;
import com.readverse.service.CritiqueManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for critique management operations
 * Handles submission, modification, and engagement tracking for reader critiques
 * 
 * @author Manish Singh Chouhan
 */
@RestController
@RequestMapping("/critiques")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class CritiqueController {
    
    private final CritiqueManagementService critiqueService;
    
    /**
     * Submits a new critique for a publication
     * POST /critiques
     */
    @PostMapping
    public ResponseEntity<CritiqueResponse> submitCritique(
            @Valid @RequestBody CritiqueSubmissionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        log.info("Submitting critique for publication {} by {}", 
            request.getTargetPublicationId(), userDetails.getUsername());
        CritiqueResponse response = critiqueService.submitCritique(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Retrieves a specific critique by ID
     * GET /critiques/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<CritiqueResponse> getCritiqueById(@PathVariable Long id) {
        log.debug("Fetching critique with ID: {}", id);
        CritiqueResponse response = critiqueService.retrieveCritique(id);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Retrieves all critiques for a specific publication
     * GET /critiques/publication/{publicationId}?page=0&size=20
     */
    @GetMapping("/publication/{publicationId}")
    public ResponseEntity<Page<CritiqueResponse>> getCritiquesForPublication(
            @PathVariable Long publicationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "submissionTimestamp") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        
        Sort.Direction sortDirection = direction.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        
        log.debug("Fetching critiques for publication: {}", publicationId);
        Page<CritiqueResponse> critiques = critiqueService.retrieveCritiquesForPublication(publicationId, pageable);
        return ResponseEntity.ok(critiques);
    }
    
    /**
     * Retrieves all critiques submitted by a specific member
     * GET /critiques/member/{memberHandle}
     */
    @GetMapping("/member/{memberHandle}")
    public ResponseEntity<List<CritiqueResponse>> getCritiquesByMember(@PathVariable String memberHandle) {
        log.info("Fetching critiques by member: {}", memberHandle);
        List<CritiqueResponse> critiques = critiqueService.retrieveCritiquesByMember(memberHandle);
        return ResponseEntity.ok(critiques);
    }
    
    /**
     * Retrieves most endorsed critiques for a publication
     * GET /critiques/publication/{publicationId}/top-endorsed?limit=5
     */
    @GetMapping("/publication/{publicationId}/top-endorsed")
    public ResponseEntity<List<CritiqueResponse>> getTopEndorsedCritiques(
            @PathVariable Long publicationId,
            @RequestParam(defaultValue = "5") int limit) {
        
        log.debug("Fetching top endorsed critiques for publication: {}", publicationId);
        List<CritiqueResponse> critiques = critiqueService.retrieveTopEndorsedCritiques(publicationId, limit);
        return ResponseEntity.ok(critiques);
    }
    
    /**
     * Updates an existing critique
     * PUT /critiques/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<CritiqueResponse> updateCritique(
            @PathVariable Long id,
            @Valid @RequestBody CritiqueUpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        log.info("Updating critique {} by {}", id, userDetails.getUsername());
        CritiqueResponse response = critiqueService.modifyCritique(id, request, userDetails.getUsername());
        return ResponseEntity.ok(response);
    }
    
    /**
     * Deletes a critique
     * DELETE /critiques/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCritique(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        log.info("Deleting critique {} by {}", id, userDetails.getUsername());
        critiqueService.removeCritique(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Registers an endorsement for a critique
     * POST /critiques/{id}/endorse
     */
    @PostMapping("/{id}/endorse")
    public ResponseEntity<Void> endorseCritique(@PathVariable Long id) {
        log.debug("Endorsing critique: {}", id);
        critiqueService.registerEndorsement(id);
        return ResponseEntity.ok().build();
    }
    
    /**
     * Registers a disagreement for a critique
     * POST /critiques/{id}/disagree
     */
    @PostMapping("/{id}/disagree")
    public ResponseEntity<Void> disagreeCritique(@PathVariable Long id) {
        log.debug("Registering disagreement for critique: {}", id);
        critiqueService.registerDisagreement(id);
        return ResponseEntity.ok().build();
    }
}
