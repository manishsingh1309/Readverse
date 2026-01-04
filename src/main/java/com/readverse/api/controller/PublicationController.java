package com.readverse.api.controller;

import com.readverse.api.payload.PublicationCreationRequest;
import com.readverse.api.payload.PublicationResponse;
import com.readverse.service.PublicationManagementService;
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
 * REST controller for publication management operations
 * Handles CRUD operations, search, and filtering for literary publications
 * 
 * @author Manish Singh Chouhan
 */
@RestController
@RequestMapping("/publications")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class PublicationController {
    
    private final PublicationManagementService publicationService;
    
    /**
     * Creates a new publication
     * POST /publications
     */
    @PostMapping
    public ResponseEntity<PublicationResponse> createPublication(
            @Valid @RequestBody PublicationCreationRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        log.info("Creating publication: {} by {}", request.getWorkTitle(), userDetails.getUsername());
        PublicationResponse response = publicationService.initiatePublication(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Retrieves a single publication by ID
     * GET /publications/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<PublicationResponse> getPublicationById(@PathVariable Long id) {
        log.debug("Fetching publication with ID: {}", id);
        PublicationResponse response = publicationService.retrievePublication(id);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Retrieves all publications with pagination
     * GET /publications?page=0&size=20&sort=workTitle,asc
     */
    @GetMapping
    public ResponseEntity<Page<PublicationResponse>> getAllPublications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "registrationTimestamp") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        
        Sort.Direction sortDirection = direction.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        
        log.debug("Fetching publications - page: {}, size: {}", page, size);
        Page<PublicationResponse> publications = publicationService.retrieveAllPublications(pageable);
        return ResponseEntity.ok(publications);
    }
    
    /**
     * Searches publications by keyword
     * GET /publications/search?query=fiction&page=0&size=20
     */
    @GetMapping("/search")
    public ResponseEntity<Page<PublicationResponse>> searchPublications(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        log.info("Searching publications with query: {}", query);
        Page<PublicationResponse> results = publicationService.executeSearch(query, pageable);
        return ResponseEntity.ok(results);
    }
    
    /**
     * Filters publications by category
     * GET /publications/category/{categoryName}?page=0&size=20
     */
    @GetMapping("/category/{categoryName}")
    public ResponseEntity<Page<PublicationResponse>> getPublicationsByCategory(
            @PathVariable String categoryName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        log.info("Fetching publications for category: {}", categoryName);
        Page<PublicationResponse> results = publicationService.filterByCategory(categoryName, pageable);
        return ResponseEntity.ok(results);
    }
    
    /**
     * Retrieves top-rated publications
     * GET /publications/top-rated?minScore=4.0&limit=10
     */
    @GetMapping("/top-rated")
    public ResponseEntity<List<PublicationResponse>> getTopRatedPublications(
            @RequestParam(defaultValue = "4.0") Double minScore,
            @RequestParam(defaultValue = "10") int limit) {
        
        log.debug("Fetching top-rated publications with minimum score: {}", minScore);
        List<PublicationResponse> results = publicationService.retrieveTopQualityPublications(minScore, limit);
        return ResponseEntity.ok(results);
    }
    
    /**
     * Retrieves publications by creator
     * GET /publications/creator/{memberHandle}
     */
    @GetMapping("/creator/{memberHandle}")
    public ResponseEntity<List<PublicationResponse>> getPublicationsByCreator(@PathVariable String memberHandle) {
        log.info("Fetching publications by creator: {}", memberHandle);
        List<PublicationResponse> results = publicationService.retrievePublicationsByCreator(memberHandle);
        return ResponseEntity.ok(results);
    }
    
    /**
     * Updates an existing publication
     * PUT /publications/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<PublicationResponse> updatePublication(
            @PathVariable Long id,
            @Valid @RequestBody PublicationCreationRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        log.info("Updating publication {} by {}", id, userDetails.getUsername());
        PublicationResponse response = publicationService.modifyPublication(id, request, userDetails.getUsername());
        return ResponseEntity.ok(response);
    }
    
    /**
     * Deletes a publication
     * DELETE /publications/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePublication(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        log.info("Deleting publication {} by {}", id, userDetails.getUsername());
        publicationService.removePublication(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
