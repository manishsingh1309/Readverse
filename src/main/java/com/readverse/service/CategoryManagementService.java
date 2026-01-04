package com.readverse.service;

import com.readverse.api.payload.CategoryCreationRequest;
import com.readverse.api.payload.CategoryResponse;
import com.readverse.domain.entity.Category;
import com.readverse.infrastructure.repository.CategoryDataRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for managing content categories and taxonomies
 * Handles category CRUD operations and publication classification
 * 
 * @author Manish Singh Chouhan
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CategoryManagementService {
    
    private final CategoryDataRepository categoryRepository;
    
    /**
     * Transforms category entity to response DTO
     */
    public CategoryResponse transformToResponse(Category category) {
        if (category == null) {
            return null;
        }
        
        return CategoryResponse.builder()
            .categoryId(category.getCategoryId())
            .categoryLabel(category.getCategoryLabel())
            .urlFriendlyIdentifier(category.getUrlFriendlyIdentifier())
            .categoryDescription(category.getCategoryDescription())
            .enabledForUse(category.getEnabledForUse())
            .displaySequence(category.getDisplaySequence())
            .publicationCount(category.getPublicationCount())
            .registrationTimestamp(category.getRegistrationTimestamp())
            .modificationTimestamp(category.getModificationTimestamp())
            .build();
    }
    
    /**
     * Creates a new category
     */
    public CategoryResponse initiateCategory(CategoryCreationRequest request) {
        log.info("Creating new category: {}", request.getCategoryLabel());
        
        // Check for duplicates
        if (categoryRepository.existsByCategoryLabel(request.getCategoryLabel())) {
            throw new IllegalArgumentException(
                "A category with label '" + request.getCategoryLabel() + "' already exists");
        }
        
        Category category = Category.builder()
            .categoryLabel(request.getCategoryLabel())
            .categoryDescription(request.getCategoryDescription())
            .displaySequence(request.getDisplaySequence())
            .enabledForUse(true)
            .build();
        
        Category saved = categoryRepository.save(category);
        log.info("Category created successfully with ID: {}", saved.getCategoryId());
        
        return transformToResponse(saved);
    }
    
    /**
     * Retrieves a specific category by ID
     */
    @Transactional(readOnly = true)
    public CategoryResponse retrieveCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
            .orElseThrow(() -> new EntityNotFoundException("Category not found with ID: " + categoryId));
        
        return transformToResponse(category);
    }
    
    /**
     * Retrieves a category by its label
     */
    @Transactional(readOnly = true)
    public CategoryResponse retrieveCategoryByLabel(String label) {
        Category category = categoryRepository.findByCategoryLabel(label)
            .orElseThrow(() -> new EntityNotFoundException("Category not found: " + label));
        
        return transformToResponse(category);
    }
    
    /**
     * Retrieves all active categories
     */
    @Transactional(readOnly = true)
    public List<CategoryResponse> retrieveAllActiveCategories() {
        return categoryRepository.retrieveAllActiveCategories().stream()
            .map(this::transformToResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * Retrieves most popular categories by publication count
     */
    @Transactional(readOnly = true)
    public List<CategoryResponse> retrievePopularCategories() {
        return categoryRepository.locateMostPopularCategories().stream()
            .map(this::transformToResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * Updates an existing category
     */
    public CategoryResponse modifyCategory(Long categoryId, CategoryCreationRequest request) {
        Category category = categoryRepository.findById(categoryId)
            .orElseThrow(() -> new EntityNotFoundException("Category not found with ID: " + categoryId));
        
        if (request.getCategoryLabel() != null) {
            category.setCategoryLabel(request.getCategoryLabel());
        }
        if (request.getCategoryDescription() != null) {
            category.setCategoryDescription(request.getCategoryDescription());
        }
        if (request.getDisplaySequence() != null) {
            category.setDisplaySequence(request.getDisplaySequence());
        }
        
        Category updated = categoryRepository.save(category);
        log.info("Category {} updated", categoryId);
        
        return transformToResponse(updated);
    }
    
    /**
     * Deactivates a category (soft delete)
     */
    public void deactivateCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
            .orElseThrow(() -> new EntityNotFoundException("Category not found with ID: " + categoryId));
        
        category.setEnabledForUse(false);
        categoryRepository.save(category);
        log.info("Category {} deactivated", categoryId);
    }
    
    /**
     * Permanently removes a category
     */
    public void removeCategory(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new EntityNotFoundException("Category not found with ID: " + categoryId);
        }
        
        categoryRepository.deleteById(categoryId);
        log.info("Category {} permanently removed", categoryId);
    }
}
