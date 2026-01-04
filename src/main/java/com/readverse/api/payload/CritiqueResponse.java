package com.readverse.api.payload;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for Critique responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CritiqueResponse {
    private Long critiqueId;
    private String detailedFeedback;
    private Integer assessmentScore;
    private String feedbackHeadline;
    private Integer endorsementCount;
    private Integer disagreementCount;
    private String reviewingMemberHandle;
    private Long targetPublicationId;
    private String publicationTitle;
    private LocalDateTime submissionTimestamp;
    private LocalDateTime modificationTimestamp;
    private Boolean spotlightedFlag;
}
