package com.readverse.domain.entity;

import com.readverse.domain.enums.PublicationLifecycle;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Core entity representing a literary publication in the system
 * Supports comprehensive metadata tracking and relationships
 * 
 * @author Manish Singh Chouhan
 */
@Entity
@Table(name = "publications", indexes = {
    @Index(name = "idx_pub_title", columnList = "workTitle"),
    @Index(name = "idx_pub_identifier", columnList = "catalogIdentifier"),
    @Index(name = "idx_pub_creator", columnList = "primaryCreator_id"),
    @Index(name = "idx_pub_quality_score", columnList = "qualityScore"),
    @Index(name = "idx_pub_release_date", columnList = "releaseDate"),
    @Index(name = "idx_pub_lifecycle", columnList = "lifecycleStatus"),
    @Index(name = "idx_pub_registration", columnList = "registrationTimestamp"),
    @Index(name = "idx_pub_title_creator", columnList = "workTitle, primaryCreator_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(exclude = {"primaryCreator", "contributingAuthors", "categories", "critiques"})
@ToString(exclude = {"primaryCreator", "contributingAuthors", "categories", "critiques"})
public class Publication {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long publicationId;

    @Column(nullable = false, unique = true, length = 300)
    private String workTitle;

    @Column(length = 600)
    private String auxiliaryTitle;

    @Column(unique = true, length = 25, name = "catalogIdentifier")
    private String catalogIdentifier; // ISBN equivalent

    @Column(length = 25, name = "extendedIdentifier")
    private String extendedIdentifier; // ISBN-13 equivalent

    @Column(columnDefinition = "TEXT", name = "contentDescription")
    private String contentDescription;

    @Column(name = "releaseDate")
    private LocalDate releaseDate;

    @Column(name = "contentLength")
    private Integer contentLength; // page count equivalent

    @Column(length = 60, name = "primaryLanguage")
    private String primaryLanguage;

    @Column(length = 250, name = "publishingHouse")
    private String publishingHouse;

    @Column(name = "coverArtworkUri", length = 600)
    private String coverArtworkUri;

    @Column(name = "marketPrice", precision = 10, scale = 2)
    private BigDecimal marketPrice;

    @Column(length = 15, name = "pricingCurrency")
    private String pricingCurrency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "lifecycleStatus")
    @Builder.Default
    private PublicationLifecycle lifecycleStatus = PublicationLifecycle.PUBLISHED;

    @Column(name = "qualityScore")
    private Double qualityScore; // average rating equivalent

    @Column(name = "assessmentCount")
    @Builder.Default
    private Integer assessmentCount = 0; // review count equivalent

    @Column(name = "aggregatedScore")
    @Builder.Default
    private Long aggregatedScore = 0L; // total rating sum equivalent

    @Column(name = "visibilityMetric")
    @Builder.Default
    private Long visibilityMetric = 0L; // view count equivalent

    @Column(name = "enabledFlag")
    @Builder.Default
    private Boolean enabledFlag = true;

    @Column(name = "highlightedWork")
    @Builder.Default
    private Boolean highlightedWork = false;

    @Column(name = "topSeller")
    @Builder.Default
    private Boolean topSeller = false;

    @Column(name = "complimentaryAccess")
    @Builder.Default
    private Boolean complimentaryAccess = false;

    // Relationship mappings with unique naming
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "primaryCreator_id", nullable = false)
    private Member primaryCreator;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "publication_collaborators",
        joinColumns = @JoinColumn(name = "publication_id"),
        inverseJoinColumns = @JoinColumn(name = "collaborator_id"),
        indexes = {
            @Index(name = "idx_collab_pub", columnList = "publication_id"),
            @Index(name = "idx_collab_member", columnList = "collaborator_id")
        }
    )
    @Builder.Default
    private Set<Member> contributingAuthors = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "publication_classification",
        joinColumns = @JoinColumn(name = "publication_id"),
        inverseJoinColumns = @JoinColumn(name = "category_id"),
        indexes = {
            @Index(name = "idx_class_pub", columnList = "publication_id"),
            @Index(name = "idx_class_cat", columnList = "category_id")
        }
    )
    @Builder.Default
    private Set<Category> categories = new HashSet<>();

    @OneToMany(mappedBy = "targetPublication", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Critique> critiques = new HashSet<>();

    @Column(name = "initiatedBy", updatable = false)
    private String initiatedBy;

    @Column(name = "lastModifiedBy")
    private String lastModifiedBy;

    @CreationTimestamp
    @Column(name = "registrationTimestamp", nullable = false, updatable = false)
    private LocalDateTime registrationTimestamp;

    @UpdateTimestamp
    @Column(name = "modificationTimestamp", nullable = false)
    private LocalDateTime modificationTimestamp;

    /**
     * Custom validation logic executed before persistence operations
     * Ensures data integrity and business rule compliance
     */
    @PrePersist
    @PreUpdate
    private void enforceBusinessRules() {
        if (contentLength != null && contentLength <= 0) {
            throw new IllegalArgumentException("Content length must be a positive value");
        }
        if (marketPrice != null && marketPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Market price cannot be negative");
        }
        // Auto-calculate quality score from aggregated data
        if (assessmentCount != null && assessmentCount > 0 && aggregatedScore != null) {
            this.qualityScore = aggregatedScore.doubleValue() / assessmentCount;
        }
    }
    
    /**
     * Increments the visibility metric when publication is accessed
     */
    public void recordView() {
        this.visibilityMetric = (this.visibilityMetric == null ? 0L : this.visibilityMetric) + 1;
    }
    
    /**
     * Updates rating statistics when a new critique is added
     */
    public void updateRatingStatistics(Integer newRating) {
        this.assessmentCount = (this.assessmentCount == null ? 0 : this.assessmentCount) + 1;
        this.aggregatedScore = (this.aggregatedScore == null ? 0L : this.aggregatedScore) + newRating;
        this.qualityScore = this.aggregatedScore.doubleValue() / this.assessmentCount;
    }
}
