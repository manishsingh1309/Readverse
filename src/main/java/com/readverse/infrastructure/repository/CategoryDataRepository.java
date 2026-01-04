package com.readverse.infrastructure.repository;

import com.readverse.domain.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Category entity data access
 * Manages taxonomic classification queries
 */
@Repository
public interface CategoryDataRepository extends JpaRepository<Category, Long> {
    
    Optional<Category> findByCategoryLabel(String categoryLabel);
    
    Optional<Category> findByUrlFriendlyIdentifier(String identifier);
    
    @Query("SELECT c FROM Category c WHERE c.enabledForUse = true ORDER BY c.displaySequence ASC, c.categoryLabel ASC")
    List<Category> retrieveAllActiveCategories();
    
    @Query("SELECT c FROM Category c JOIN c.associatedPublications p GROUP BY c ORDER BY COUNT(p) DESC")
    List<Category> locateMostPopularCategories();
    
    @Query("SELECT COUNT(p) FROM Category c JOIN c.associatedPublications p WHERE c.categoryId = :categoryId")
    Long countPublicationsInCategory(@Param("categoryId") Long categoryId);
    
    boolean existsByCategoryLabel(String categoryLabel);
    
    boolean existsByUrlFriendlyIdentifier(String identifier);
}
