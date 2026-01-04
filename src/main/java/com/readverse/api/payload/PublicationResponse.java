package com.readverse.api.payload;

import com.readverse.domain.enums.PublicationLifecycle;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Transfer Object for Publication entity
 * Used for API responses with computed fields
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublicationResponse {
    private Long publicationId;
    private String workTitle;
    private String auxiliaryTitle;
    private String catalogIdentifier;
    private String contentDescription;
    private LocalDate releaseDate;
    private Double qualityScore;
    private PublicationLifecycle lifecycleStatus;
    private String publishingHouse;
    private String primaryCreatorHandle;
    
    @Builder.Default
    private List<String> categoryLabels = new ArrayList<>();
    
    @Builder.Default
    private List<String> contributorHandles = new ArrayList<>();
    
    private Integer assessmentCount;
    private Long visibilityMetric;
    private BigDecimal marketPrice;
    private String pricingCurrency;
    private LocalDateTime registrationTimestamp;
    private LocalDateTime modificationTimestamp;
}
