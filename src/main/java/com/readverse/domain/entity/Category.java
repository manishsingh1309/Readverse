package com.readverse.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents a thematic classification for organizing literary publications
 * Enables taxonomy-based discovery and filtering
 * 
 * @author Manish Singh Chouhan
 */
@Entity
@Table(name = "content_categories", indexes = {
    @Index(name = "idx_category_label", columnList = "categoryLabel"),
    @Index(name = "idx_category_identifier", columnList = "urlFriendlyIdentifier")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(exclude = {"associatedPublications"})
@ToString(exclude = {"associatedPublications"})
public class Category {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long categoryId;

    @Column(nullable = false, unique = true, length = 120, name = "categoryLabel")
    private String categoryLabel; // name equivalent

    @Column(nullable = false, unique = true, length = 120, name = "urlFriendlyIdentifier")
    private String urlFriendlyIdentifier; // slug equivalent

    @Column(columnDefinition = "TEXT", name = "categoryDescription")
    private String categoryDescription;

    @Column(name = "enabledForUse")
    @Builder.Default
    private Boolean enabledForUse = true; // is_active equivalent

    @Column(name = "displaySequence")
    private Integer displaySequence; // for ordering categories

    @ManyToMany(mappedBy = "categories", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Publication> associatedPublications = new HashSet<>();

    @CreationTimestamp
    @Column(name = "registrationTimestamp", nullable = false, updatable = false)
    private LocalDateTime registrationTimestamp;

    @UpdateTimestamp
    @Column(name = "modificationTimestamp", nullable = false)
    private LocalDateTime modificationTimestamp;
    
    /**
     * Generates URL-friendly identifier from category label if not explicitly set
     */
    @PrePersist
    private void generateIdentifier() {
        if (this.urlFriendlyIdentifier == null || this.urlFriendlyIdentifier.isEmpty()) {
            this.urlFriendlyIdentifier = this.categoryLabel
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        }
    }
    
    /**
     * Returns the count of publications associated with this category
     */
    public int getPublicationCount() {
        return associatedPublications != null ? associatedPublications.size() : 0;
    }
}
