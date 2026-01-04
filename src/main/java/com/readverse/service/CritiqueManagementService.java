package com.readverse.service;

import com.readverse.api.payload.CritiqueResponse;
import com.readverse.api.payload.CritiqueSubmissionRequest;
import com.readverse.api.payload.CritiqueUpdateRequest;
import com.readverse.domain.entity.Critique;
import com.readverse.domain.entity.Member;
import com.readverse.domain.entity.Publication;
import com.readverse.infrastructure.repository.CritiqueDataRepository;
import com.readverse.infrastructure.repository.MemberDataRepository;
import com.readverse.infrastructure.repository.PublicationDataRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for managing reader critiques and assessments
 * Handles feedback submission, validation, and engagement tracking
 * 
 * @author Manish Singh Chouhan
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CritiqueManagementService {
    
    private final CritiqueDataRepository critiqueRepository;
    private final MemberDataRepository memberRepository;
    private final PublicationDataRepository publicationRepository;
    
    /**
     * Transforms critique entity to response DTO
     */
    public CritiqueResponse transformToResponse(Critique critique) {
        if (critique == null) {
            return null;
        }
        
        return CritiqueResponse.builder()
            .critiqueId(critique.getCritiqueId())
            .detailedFeedback(critique.getDetailedFeedback())
            .assessmentScore(critique.getAssessmentScore())
            .feedbackHeadline(critique.getFeedbackHeadline())
            .endorsementCount(critique.getEndorsementCount())
            .disagreementCount(critique.getDisagreementCount())
            .reviewingMemberHandle(critique.getReviewingMember() != null ? 
                critique.getReviewingMember().getMemberHandle() : null)
            .targetPublicationId(critique.getTargetPublication() != null ? 
                critique.getTargetPublication().getPublicationId() : null)
            .publicationTitle(critique.getTargetPublication() != null ? 
                critique.getTargetPublication().getWorkTitle() : null)
            .submissionTimestamp(critique.getSubmissionTimestamp())
            .modificationTimestamp(critique.getModificationTimestamp())
            .spotlightedFlag(critique.getSpotlightedFlag())
            .build();
    }
    
    /**
     * Submits a new critique for a publication
     */
    public CritiqueResponse submitCritique(CritiqueSubmissionRequest request, String memberHandle) {
        log.info("Submitting critique for publication {} by member {}", request.getTargetPublicationId(), memberHandle);
        
        // Locate member and publication
        Member member = memberRepository.findByMemberHandle(memberHandle)
            .orElseThrow(() -> new EntityNotFoundException("Member not found: " + memberHandle));
        
        Publication publication = publicationRepository.findById(request.getTargetPublicationId())
            .orElseThrow(() -> new EntityNotFoundException("Publication not found: " + request.getTargetPublicationId()));
        
        // Check for duplicate critique
        if (critiqueRepository.existsByReviewingMember_MemberIdAndTargetPublication_PublicationId(
                member.getMemberId(), publication.getPublicationId())) {
            throw new IllegalArgumentException("You have already submitted a critique for this publication");
        }
        
        // Create critique
        Critique critique = Critique.builder()
            .detailedFeedback(request.getDetailedFeedback())
            .assessmentScore(request.getAssessmentScore())
            .feedbackHeadline(request.getFeedbackHeadline())
            .reviewingMember(member)
            .targetPublication(publication)
            .build();
        
        Critique saved = critiqueRepository.save(critique);
        
        // Update publication statistics
        publication.updateRatingStatistics(request.getAssessmentScore());
        publicationRepository.save(publication);
        
        log.info("Critique submitted successfully with ID: {}", saved.getCritiqueId());
        return transformToResponse(saved);
    }
    
    /**
     * Retrieves a specific critique by ID
     */
    @Transactional(readOnly = true)
    public CritiqueResponse retrieveCritique(Long critiqueId) {
        Critique critique = critiqueRepository.findById(critiqueId)
            .orElseThrow(() -> new EntityNotFoundException("Critique not found with ID: " + critiqueId));
        
        return transformToResponse(critique);
    }
    
    /**
     * Retrieves all critiques for a specific publication
     */
    @Transactional(readOnly = true)
    public Page<CritiqueResponse> retrieveCritiquesForPublication(Long publicationId, Pageable pageable) {
        return critiqueRepository.findByTargetPublication_PublicationIdAndVisibilityFlag(publicationId, true, pageable)
            .map(this::transformToResponse);
    }
    
    /**
     * Retrieves all critiques submitted by a specific member
     */
    @Transactional(readOnly = true)
    public List<CritiqueResponse> retrieveCritiquesByMember(String memberHandle) {
        Member member = memberRepository.findByMemberHandle(memberHandle)
            .orElseThrow(() -> new EntityNotFoundException("Member not found: " + memberHandle));
        
        return critiqueRepository.findByReviewingMember_MemberId(member.getMemberId()).stream()
            .map(this::transformToResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * Updates an existing critique
     */
    public CritiqueResponse modifyCritique(Long critiqueId, CritiqueUpdateRequest request, String memberHandle) {
        Critique critique = critiqueRepository.findById(critiqueId)
            .orElseThrow(() -> new EntityNotFoundException("Critique not found with ID: " + critiqueId));
        
        // Verify ownership
        if (!critique.getReviewingMember().getMemberHandle().equals(memberHandle)) {
            throw new SecurityException("You can only modify your own critiques");
        }
        
        // Update fields
        if (request.getDetailedFeedback() != null) {
            critique.setDetailedFeedback(request.getDetailedFeedback());
        }
        if (request.getAssessmentScore() != null) {
            // Recalculate publication statistics if score changed
            Integer oldScore = critique.getAssessmentScore();
            critique.setAssessmentScore(request.getAssessmentScore());
            
            if (!oldScore.equals(request.getAssessmentScore())) {
                Publication publication = critique.getTargetPublication();
                publication.setAggregatedScore(publication.getAggregatedScore() - oldScore + request.getAssessmentScore());
                publication.setQualityScore(publication.getAggregatedScore().doubleValue() / publication.getAssessmentCount());
                publicationRepository.save(publication);
            }
        }
        if (request.getFeedbackHeadline() != null) {
            critique.setFeedbackHeadline(request.getFeedbackHeadline());
        }
        
        Critique updated = critiqueRepository.save(critique);
        log.info("Critique {} updated by {}", critiqueId, memberHandle);
        
        return transformToResponse(updated);
    }
    
    /**
     * Removes a critique
     */
    public void removeCritique(Long critiqueId, String memberHandle) {
        Critique critique = critiqueRepository.findById(critiqueId)
            .orElseThrow(() -> new EntityNotFoundException("Critique not found with ID: " + critiqueId));
        
        // Verify ownership
        if (!critique.getReviewingMember().getMemberHandle().equals(memberHandle)) {
            throw new SecurityException("You can only remove your own critiques");
        }
        
        // Update publication statistics
        Publication publication = critique.getTargetPublication();
        publication.setAssessmentCount(publication.getAssessmentCount() - 1);
        publication.setAggregatedScore(publication.getAggregatedScore() - critique.getAssessmentScore());
        if (publication.getAssessmentCount() > 0) {
            publication.setQualityScore(publication.getAggregatedScore().doubleValue() / publication.getAssessmentCount());
        } else {
            publication.setQualityScore(null);
        }
        publicationRepository.save(publication);
        
        critiqueRepository.delete(critique);
        log.info("Critique {} removed by {}", critiqueId, memberHandle);
    }
    
    /**
     * Records an endorsement for a critique
     */
    public void registerEndorsement(Long critiqueId) {
        Critique critique = critiqueRepository.findById(critiqueId)
            .orElseThrow(() -> new EntityNotFoundException("Critique not found with ID: " + critiqueId));
        
        critique.registerEndorsement();
        critiqueRepository.save(critique);
        log.debug("Endorsement registered for critique {}", critiqueId);
    }
    
    /**
     * Records a disagreement for a critique
     */
    public void registerDisagreement(Long critiqueId) {
        Critique critique = critiqueRepository.findById(critiqueId)
            .orElseThrow(() -> new EntityNotFoundException("Critique not found with ID: " + critiqueId));
        
        critique.registerDisagreement();
        critiqueRepository.save(critique);
        log.debug("Disagreement registered for critique {}", critiqueId);
    }
    
    /**
     * Retrieves most endorsed critiques for a publication
     */
    @Transactional(readOnly = true)
    public List<CritiqueResponse> retrieveTopEndorsedCritiques(Long publicationId, int limit) {
        return critiqueRepository.retrieveMostEndorsedCritiques(publicationId, Pageable.ofSize(limit)).stream()
            .map(this::transformToResponse)
            .collect(Collectors.toList());
    }
}
