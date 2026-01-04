package com.readverse.service;

import com.readverse.api.payload.PublicationCreationRequest;
import com.readverse.api.payload.PublicationResponse;
import com.readverse.core.exception.PublicationDuplicateException;
import com.readverse.domain.entity.Category;
import com.readverse.domain.entity.Member;
import com.readverse.domain.entity.Publication;
import com.readverse.infrastructure.repository.CategoryDataRepository;
import com.readverse.infrastructure.repository.MemberDataRepository;
import com.readverse.infrastructure.repository.PublicationDataRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service layer for managing publication lifecycle and operations
 * Orchestrates business logic for literary content management
 * 
 * @author Manish Singh Chouhan
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PublicationManagementService {
    
    private final PublicationDataRepository publicationRepository;
    private final MemberDataRepository memberRepository;
    private final CategoryDataRepository categoryRepository;
    
    /**
     * Transforms entity to response DTO with computed fields
     */
    public PublicationResponse transformToResponse(Publication publication) {
        if (publication == null) {
            return null;
        }
        
        return PublicationResponse.builder()
            .publicationId(publication.getPublicationId())
            .workTitle(publication.getWorkTitle())
            .auxiliaryTitle(publication.getAuxiliaryTitle())
            .catalogIdentifier(publication.getCatalogIdentifier())
            .contentDescription(publication.getContentDescription())
            .releaseDate(publication.getReleaseDate())
            .qualityScore(publication.getQualityScore())
            .lifecycleStatus(publication.getLifecycleStatus())
            .publishingHouse(publication.getPublishingHouse())
            .primaryCreatorHandle(publication.getPrimaryCreator() != null ? 
                publication.getPrimaryCreator().getMemberHandle() : null)
            .categoryLabels(publication.getCategories() != null ? 
                publication.getCategories().stream()
                    .map(Category::getCategoryLabel)
                    .collect(Collectors.toList()) : List.of())
            .contributorHandles(publication.getContributingAuthors() != null ? 
                publication.getContributingAuthors().stream()
                    .map(Member::getMemberHandle)
                    .collect(Collectors.toList()) : List.of())
            .assessmentCount(publication.getAssessmentCount())
            .visibilityMetric(publication.getVisibilityMetric())
            .marketPrice(publication.getMarketPrice())
            .pricingCurrency(publication.getPricingCurrency())
            .registrationTimestamp(publication.getRegistrationTimestamp())
            .modificationTimestamp(publication.getModificationTimestamp())
            .build();
    }
    
    /**
     * Creates a new publication with validation and relationship management
     */
    public PublicationResponse initiatePublication(PublicationCreationRequest request, String creatorHandle) {
        log.info("Initiating new publication: {} by creator: {}", request.getWorkTitle(), creatorHandle);
        
        // Verify uniqueness
        if (publicationRepository.existsByWorkTitle(request.getWorkTitle())) {
            throw new PublicationDuplicateException(
                "A publication with title '" + request.getWorkTitle() + "' already exists in the catalog");
        }
        
        if (request.getCatalogIdentifier() != null && 
            publicationRepository.existsByCatalogIdentifier(request.getCatalogIdentifier())) {
            throw new PublicationDuplicateException(
                "A publication with catalog identifier '" + request.getCatalogIdentifier() + "' already exists");
        }
        
        // Locate the creator
        Member creator = memberRepository.findByMemberHandle(creatorHandle)
            .orElseThrow(() -> new EntityNotFoundException("Creator not found: " + creatorHandle));
        
        // Build the publication entity
        Publication publication = Publication.builder()
            .workTitle(request.getWorkTitle())
            .auxiliaryTitle(request.getAuxiliaryTitle())
            .catalogIdentifier(request.getCatalogIdentifier())
            .contentDescription(request.getContentDescription())
            .releaseDate(request.getReleaseDate())
            .contentLength(request.getContentLength())
            .primaryLanguage(request.getPrimaryLanguage())
            .publishingHouse(request.getPublishingHouse())
            .marketPrice(request.getMarketPrice())
            .pricingCurrency(request.getPricingCurrency())
            .primaryCreator(creator)
            .categories(new HashSet<>())
            .contributingAuthors(new HashSet<>())
            .build();
        
        // Associate categories
        if (request.getCategoryLabels() != null && !request.getCategoryLabels().isEmpty()) {
            Set<Category> categories = request.getCategoryLabels().stream()
                .map(label -> categoryRepository.findByCategoryLabel(label)
                    .orElseThrow(() -> new EntityNotFoundException("Category not found: " + label)))
                .collect(Collectors.toSet());
            publication.setCategories(categories);
        }
        
        // Associate contributors
        if (request.getContributorHandles() != null && !request.getContributorHandles().isEmpty()) {
            Set<Member> contributors = request.getContributorHandles().stream()
                .map(handle -> memberRepository.findByMemberHandle(handle)
                    .orElseThrow(() -> new EntityNotFoundException("Contributor not found: " + handle)))
                .collect(Collectors.toSet());
            publication.setContributingAuthors(contributors);
        }
        
        Publication savedPublication = publicationRepository.save(publication);
        log.info("Publication created successfully with ID: {}", savedPublication.getPublicationId());
        
        return transformToResponse(savedPublication);
    }
    
    /**
     * Retrieves a single publication and increments view count
     */
    @Transactional
    public PublicationResponse retrievePublication(Long publicationId) {
        Publication publication = publicationRepository.findById(publicationId)
            .orElseThrow(() -> new EntityNotFoundException("Publication not found with ID: " + publicationId));
        
        publication.recordView();
        publicationRepository.save(publication);
        
        return transformToResponse(publication);
    }
    
    /**
     * Retrieves all publications with pagination support
     */
    @Transactional(readOnly = true)
    public Page<PublicationResponse> retrieveAllPublications(Pageable pageable) {
        return publicationRepository.findAll(pageable)
            .map(this::transformToResponse);
    }
    
    /**
     * Searches publications by keyword in title and description
     */
    @Transactional(readOnly = true)
    public Page<PublicationResponse> executeSearch(String searchTerm, Pageable pageable) {
        return publicationRepository.executeFullTextSearch(searchTerm, pageable)
            .map(this::transformToResponse);
    }
    
    /**
     * Filters publications by category
     */
    @Transactional(readOnly = true)
    public Page<PublicationResponse> filterByCategory(String categoryName, Pageable pageable) {
        return publicationRepository.locatePublicationsByCategory(categoryName, pageable)
            .map(this::transformToResponse);
    }
    
    /**
     * Retrieves top-rated publications
     */
    @Transactional(readOnly = true)
    public List<PublicationResponse> retrieveTopQualityPublications(Double minScore, int limit) {
        return publicationRepository.findHighQualityPublications(minScore).stream()
            .limit(limit)
            .map(this::transformToResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * Updates an existing publication
     */
    public PublicationResponse modifyPublication(Long publicationId, PublicationCreationRequest request, String requesterHandle) {
        Publication publication = publicationRepository.findById(publicationId)
            .orElseThrow(() -> new EntityNotFoundException("Publication not found with ID: " + publicationId));
        
        // Verify ownership or admin rights
        if (!publication.getPrimaryCreator().getMemberHandle().equals(requesterHandle)) {
            throw new SecurityException("Only the primary creator can modify this publication");
        }
        
        // Update fields
        if (request.getWorkTitle() != null) {
            publication.setWorkTitle(request.getWorkTitle());
        }
        if (request.getAuxiliaryTitle() != null) {
            publication.setAuxiliaryTitle(request.getAuxiliaryTitle());
        }
        if (request.getContentDescription() != null) {
            publication.setContentDescription(request.getContentDescription());
        }
        if (request.getMarketPrice() != null) {
            publication.setMarketPrice(request.getMarketPrice());
        }
        
        Publication updated = publicationRepository.save(publication);
        log.info("Publication {} updated by {}", publicationId, requesterHandle);
        
        return transformToResponse(updated);
    }
    
    /**
     * Removes a publication from the catalog
     */
    public void removePublication(Long publicationId, String requesterHandle) {
        Publication publication = publicationRepository.findById(publicationId)
            .orElseThrow(() -> new EntityNotFoundException("Publication not found with ID: " + publicationId));
        
        // Verify ownership
        if (!publication.getPrimaryCreator().getMemberHandle().equals(requesterHandle)) {
            throw new SecurityException("Only the primary creator can remove this publication");
        }
        
        publicationRepository.delete(publication);
        log.info("Publication {} removed by {}", publicationId, requesterHandle);
    }
    
    /**
     * Retrieves publications by specific creator
     */
    @Transactional(readOnly = true)
    public List<PublicationResponse> retrievePublicationsByCreator(String memberHandle) {
        Member creator = memberRepository.findByMemberHandle(memberHandle)
            .orElseThrow(() -> new EntityNotFoundException("Member not found: " + memberHandle));
        
        return publicationRepository.findByPrimaryCreator_MemberId(creator.getMemberId()).stream()
            .map(this::transformToResponse)
            .collect(Collectors.toList());
    }
}
