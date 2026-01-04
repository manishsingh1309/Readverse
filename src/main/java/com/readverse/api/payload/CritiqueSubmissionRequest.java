package com.readverse.api.payload;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload for submitting new critiques
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CritiqueSubmissionRequest {
    
    @NotBlank(message = "Detailed feedback is required")
    @Size(min = 20, max = 5000, message = "Feedback must be between 20 and 5000 characters")
    private String detailedFeedback;
    
    @NotNull(message = "Assessment score is required")
    @Min(value = 1, message = "Assessment score must be at least 1")
    @Max(value = 5, message = "Assessment score cannot exceed 5")
    private Integer assessmentScore;
    
    @Size(max = 250, message = "Feedback headline cannot exceed 250 characters")
    private String feedbackHeadline;
    
    @NotNull(message = "Target publication ID is required")
    private Long targetPublicationId;
}
