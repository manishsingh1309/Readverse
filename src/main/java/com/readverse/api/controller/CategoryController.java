package com.readverse.api.controller;

import com.readverse.api.payload.CategoryCreationRequest;
import com.readverse.api.payload.CategoryResponse;
import com.readverse.service.CategoryManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for category management operations
 * Handles CRUD operations for content classification taxonomies
 * 
 * @author Manish Singh Chouhan
 */
@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class CategoryController {
    
    private final CategoryManagementService categoryService;
    
    /**
     * Creates a new category
     * POST /categories
     */
    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryCreationRequest request) {
        log.info("Creating new category: {}", request.getCategoryLabel());
        CategoryResponse response = categoryService.initiateCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Retrieves a specific category by ID
     * GET /categories/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getCategoryById(@PathVariable Long id) {
        log.debug("Fetching category with ID: {}", id);
        CategoryResponse response = categoryService.retrieveCategory(id);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Retrieves a category by label
     * GET /categories/label/{label}
     */
    @GetMapping("/label/{label}")
    public ResponseEntity<CategoryResponse> getCategoryByLabel(@PathVariable String label) {
        log.debug("Fetching category by label: {}", label);
        CategoryResponse response = categoryService.retrieveCategoryByLabel(label);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Retrieves all active categories
     * GET /categories
     */
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllActiveCategories() {
        log.debug("Fetching all active categories");
        List<CategoryResponse> categories = categoryService.retrieveAllActiveCategories();
        return ResponseEntity.ok(categories);
    }
    
    /**
     * Retrieves most popular categories by publication count
     * GET /categories/popular
     */
    @GetMapping("/popular")
    public ResponseEntity<List<CategoryResponse>> getPopularCategories() {
        log.debug("Fetching popular categories");
        List<CategoryResponse> categories = categoryService.retrievePopularCategories();
        return ResponseEntity.ok(categories);
    }
    
    /**
     * Updates an existing category
     * PUT /categories/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryCreationRequest request) {
        
        log.info("Updating category: {}", id);
        CategoryResponse response = categoryService.modifyCategory(id, request);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Deactivates a category (soft delete)
     * PATCH /categories/{id}/deactivate
     */
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateCategory(@PathVariable Long id) {
        log.info("Deactivating category: {}", id);
        categoryService.deactivateCategory(id);
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Permanently deletes a category
     * DELETE /categories/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        log.warn("Permanently deleting category: {}", id);
        categoryService.removeCategory(id);
        return ResponseEntity.noContent().build();
    }
}
