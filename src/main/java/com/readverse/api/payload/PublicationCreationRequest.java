package com.readverse.api.payload;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Request payload for creating new publications
 * Includes comprehensive validation rules
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublicationCreationRequest {
    
    @NotBlank(message = "Work title is mandatory")
    @Size(min = 2, max = 300, message = "Work title must be between 2 and 300 characters")
    private String workTitle;
    
    @Size(max = 600, message = "Auxiliary title cannot exceed 600 characters")
    private String auxiliaryTitle;
    
    @Pattern(regexp = "^[0-9-]+$", message = "Catalog identifier must contain only numbers and hyphens")
    @Size(max = 25, message = "Catalog identifier cannot exceed 25 characters")
    private String catalogIdentifier;
    
    @Size(max = 5000, message = "Content description cannot exceed 5000 characters")
    private String contentDescription;
    
    @Past(message = "Release date must be in the past")
    private LocalDate releaseDate;
    
    @Min(value = 1, message = "Content length must be at least 1")
    @Max(value = 10000, message = "Content length cannot exceed 10000")
    private Integer contentLength;
    
    @Size(max = 60, message = "Primary language cannot exceed 60 characters")
    private String primaryLanguage;
    
    @Size(max = 250, message = "Publishing house cannot exceed 250 characters")
    private String publishingHouse;
    
    @DecimalMin(value = "0.0", inclusive = true, message = "Market price must be non-negative")
    private BigDecimal marketPrice;
    
    @Size(max = 15, message = "Pricing currency cannot exceed 15 characters")
    private String pricingCurrency;
    
    @Builder.Default
    private List<String> categoryLabels = new ArrayList<>();
    
    @Builder.Default
    private List<String> contributorHandles = new ArrayList<>();
}
