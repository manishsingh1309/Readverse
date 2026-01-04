package com.readverse.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Represents a reader's critical assessment of a literary publication
 * Captures both quantitative ratings and qualitative feedback
 * 
 * @author Manish Singh Chouhan
 */
@Entity
@Table(name = "reader_critiques", indexes = {
    @Index(name = "idx_critique_member", columnList = "reviewingMember_id"),
    @Index(name = "idx_critique_publication", columnList = "targetPublication_id"),
    @Index(name = "idx_critique_score", columnList = "assessmentScore"),
    @Index(name = "idx_critique_timestamp", columnList = "submissionTimestamp"),
    @Index(name = "idx_critique_member_pub", columnList = "reviewingMember_id, targetPublication_id")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_member_publication_critique", columnNames = {"reviewingMember_id", "targetPublication_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(exclude = {"reviewingMember", "targetPublication"})
@ToString(exclude = {"reviewingMember", "targetPublication"})
public class Critique {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long critiqueId;

    @Column(nullable = false, columnDefinition = "TEXT", name = "detailedFeedback")
    private String detailedFeedback; // content equivalent

    @Column(nullable = false, name = "assessmentScore")
    private Integer assessmentScore; // rating equivalent

    @Column(length = 250, name = "feedbackHeadline")
    private String feedbackHeadline; // title equivalent

    @Column(name = "endorsementCount")
    @Builder.Default
    private Integer endorsementCount = 0; // helpful count equivalent

    @Column(name = "disagreementCount")
    @Builder.Default
    private Integer disagreementCount = 0; // not helpful count equivalent

    @Column(name = "visibilityFlag")
    @Builder.Default
    private Boolean visibilityFlag = true; // is_active equivalent

    @Column(name = "spotlightedFlag")
    @Builder.Default
    private Boolean spotlightedFlag = false; // is_featured equivalent

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewingMember_id", nullable = false)
    private Member reviewingMember;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "targetPublication_id", nullable = false)
    private Publication targetPublication;

    @CreationTimestamp
    @Column(name = "submissionTimestamp", nullable = false, updatable = false)
    private LocalDateTime submissionTimestamp;

    @UpdateTimestamp
    @Column(name = "modificationTimestamp", nullable = false)
    private LocalDateTime modificationTimestamp;

    /**
     * Validates the assessment score before database operations
     * Enforces the 1-5 rating scale constraint
     */
    @PrePersist
    @PreUpdate
    private void validateAssessmentScore() {
        if (assessmentScore == null || assessmentScore < 1 || assessmentScore > 5) {
            throw new IllegalArgumentException("Assessment score must be between 1 and 5 stars");
        }
        if (detailedFeedback == null || detailedFeedback.trim().isEmpty()) {
            throw new IllegalArgumentException("Detailed feedback is required for critique submission");
        }
    }
    
    /**
     * Records a positive endorsement from another member
     */
    public void registerEndorsement() {
        this.endorsementCount = (this.endorsementCount == null ? 0 : this.endorsementCount) + 1;
    }
    
    /**
     * Records a disagreement from another member
     */
    public void registerDisagreement() {
        this.disagreementCount = (this.disagreementCount == null ? 0 : this.disagreementCount) + 1;
    }
    
    /**
     * Calculates the net helpfulness score
     */
    public Integer calculateHelpfulnessScore() {
        int endorsements = this.endorsementCount == null ? 0 : this.endorsementCount;
        int disagreements = this.disagreementCount == null ? 0 : this.disagreementCount;
        return endorsements - disagreements;
    }
}
