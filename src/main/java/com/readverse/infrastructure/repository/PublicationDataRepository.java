package com.readverse.infrastructure.repository;

import com.readverse.domain.entity.Publication;
import com.readverse.domain.enums.PublicationLifecycle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Publication entity data access
 * Provides custom query methods with unique naming conventions
 */
@Repository
public interface PublicationDataRepository extends JpaRepository<Publication, Long> {
    
    Optional<Publication> findByWorkTitle(String workTitle);
    
    Optional<Publication> findByCatalogIdentifier(String catalogIdentifier);
    
    List<Publication> findByPrimaryCreator_MemberId(Long creatorId);
    
    Page<Publication> findByLifecycleStatus(PublicationLifecycle status, Pageable pageable);
    
    @Query("SELECT p FROM Publication p WHERE p.qualityScore >= :minScore ORDER BY p.qualityScore DESC")
    List<Publication> findHighQualityPublications(@Param("minScore") Double minScore);
    
    @Query("SELECT p FROM Publication p WHERE p.topSeller = true ORDER BY p.assessmentCount DESC")
    List<Publication> retrieveTopSellingWorks(Pageable pageable);
    
    @Query("SELECT p FROM Publication p WHERE p.highlightedWork = true AND p.lifecycleStatus = 'PUBLISHED'")
    List<Publication> retrieveHighlightedPublications();
    
    @Query("SELECT p FROM Publication p JOIN p.categories c WHERE c.categoryLabel = :categoryName")
    Page<Publication> locatePublicationsByCategory(@Param("categoryName") String categoryName, Pageable pageable);
    
    @Query("SELECT p FROM Publication p WHERE LOWER(p.workTitle) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(p.contentDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Publication> executeFullTextSearch(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    @Query("SELECT COUNT(p) FROM Publication p WHERE p.primaryCreator.memberId = :creatorId")
    Long countPublicationsByCreator(@Param("creatorId") Long creatorId);
    
    boolean existsByWorkTitle(String workTitle);
    
    boolean existsByCatalogIdentifier(String catalogIdentifier);
}
