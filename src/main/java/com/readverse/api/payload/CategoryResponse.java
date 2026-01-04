package com.readverse.api.payload;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for Category responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResponse {
    private Long categoryId;
    private String categoryLabel;
    private String urlFriendlyIdentifier;
    private String categoryDescription;
    private Boolean enabledForUse;
    private Integer displaySequence;
    private Integer publicationCount;
    private LocalDateTime registrationTimestamp;
    private LocalDateTime modificationTimestamp;
}
