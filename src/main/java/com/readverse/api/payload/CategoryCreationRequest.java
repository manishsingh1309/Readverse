package com.readverse.api.payload;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload for creating new categories
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryCreationRequest {
    
    @NotBlank(message = "Category label is required")
    @Size(min = 2, max = 120, message = "Category label must be between 2 and 120 characters")
    private String categoryLabel;
    
    @Size(max = 5000, message = "Category description cannot exceed 5000 characters")
    private String categoryDescription;
    
    private Integer displaySequence;
}
