package com.readverse.infrastructure.repository;

import com.readverse.domain.entity.Critique;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Critique entity data access
 * Manages reader feedback and assessment queries
 */
@Repository
public interface CritiqueDataRepository extends JpaRepository<Critique, Long> {
    
    List<Critique> findByTargetPublication_PublicationId(Long publicationId);
    
    List<Critique> findByReviewingMember_MemberId(Long memberId);
    
    Page<Critique> findByTargetPublication_PublicationIdAndVisibilityFlag(Long publicationId, Boolean visible, Pageable pageable);
    
    @Query("SELECT c FROM Critique c WHERE c.targetPublication.publicationId = :pubId ORDER BY c.endorsementCount DESC")
    List<Critique> retrieveMostEndorsedCritiques(@Param("pubId") Long publicationId, Pageable pageable);
    
    @Query("SELECT c FROM Critique c WHERE c.spotlightedFlag = true AND c.visibilityFlag = true")
    List<Critique> retrieveSpotlightedCritiques();
    
    @Query("SELECT c FROM Critique c WHERE c.assessmentScore >= :minScore AND c.targetPublication.publicationId = :pubId")
    List<Critique> locateHighRatedCritiques(@Param("pubId") Long publicationId, @Param("minScore") Integer minScore);
    
    Optional<Critique> findByReviewingMember_MemberIdAndTargetPublication_PublicationId(Long memberId, Long publicationId);
    
    @Query("SELECT COUNT(c) FROM Critique c WHERE c.reviewingMember.memberId = :memberId")
    Long countCritiquesByMember(@Param("memberId") Long memberId);
    
    @Query("SELECT COUNT(c) FROM Critique c WHERE c.targetPublication.publicationId = :pubId AND c.visibilityFlag = true")
    Long countVisibleCritiquesForPublication(@Param("pubId") Long publicationId);
    
    @Query("SELECT AVG(c.assessmentScore) FROM Critique c WHERE c.targetPublication.publicationId = :pubId AND c.visibilityFlag = true")
    Double calculateAverageScore(@Param("pubId") Long publicationId);
    
    boolean existsByReviewingMember_MemberIdAndTargetPublication_PublicationId(Long memberId, Long publicationId);
}
