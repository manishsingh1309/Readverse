package com.readverse.domain.entity;

import com.readverse.domain.enums.MembershipTier;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents a registered member of the Literature Analytics Platform
 * Manages authentication, authorization, and member profile data
 * 
 * @author Manish Singh Chouhan
 */
@Entity
@Table(name = "platform_members", indexes = {
    @Index(name = "idx_member_email", columnList = "emailAddress"),
    @Index(name = "idx_member_handle", columnList = "memberHandle"),
    @Index(name = "idx_member_registration", columnList = "registrationTimestamp"),
    @Index(name = "idx_member_lastaccess", columnList = "lastAccessTimestamp")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(exclude = {"authoredPublications", "submittedCritiques"})
@ToString(exclude = {"authoredPublications", "submittedCritiques"})
public class Member {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long memberId;

    @Column(nullable = false, unique = true, length = 120, name = "memberHandle")
    private String memberHandle;

    @Column(nullable = false, unique = true, length = 280, name = "emailAddress")
    private String emailAddress;

    @Column(nullable = false, length = 280, name = "securityCredential")
    private String securityCredential; // password equivalent

    @Column(name = "givenName", length = 120)
    private String givenName;

    @Column(name = "familyName", length = 120)
    private String familyName;

    @Column(columnDefinition = "TEXT", name = "profileNarrative")
    private String profileNarrative; // biography equivalent

    @Column(name = "dateOfBirth")
    private LocalDate dateOfBirth;

    @Column(length = 120, name = "countryOfOrigin")
    private String countryOfOrigin;

    @Column(length = 280, name = "personalWebsite")
    private String personalWebsite;

    @Column(name = "accountActiveStatus")
    @Builder.Default
    private Boolean accountActiveStatus = true;

    @Column(name = "identityVerifiedFlag")
    @Builder.Default
    private Boolean identityVerifiedFlag = false;

    @Column(name = "accountSuspendedFlag")
    @Builder.Default
    private Boolean accountSuspendedFlag = false;

    @Column(name = "authenticationFailureCounter")
    @Builder.Default
    private Integer authenticationFailureCounter = 0;

    @Column(name = "lastAccessTimestamp")
    private LocalDateTime lastAccessTimestamp;

    @Column(name = "credentialModificationTimestamp")
    private LocalDateTime credentialModificationTimestamp;

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "member_permissions", joinColumns = @JoinColumn(name = "member_id"))
    @Column(name = "permission_tier", length = 60)
    @Builder.Default
    private Set<MembershipTier> permissionTiers = new HashSet<>();

    @OneToMany(mappedBy = "primaryCreator", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Publication> authoredPublications = new HashSet<>();

    @OneToMany(mappedBy = "reviewingMember", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Critique> submittedCritiques = new HashSet<>();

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
     * Initialization logic executed before entity persistence
     */
    @PrePersist
    protected void initializeDefaults() {
        if (permissionTiers.isEmpty()) {
            permissionTiers.add(MembershipTier.READER);
        }
        if (credentialModificationTimestamp == null) {
            credentialModificationTimestamp = LocalDateTime.now();
        }
    }
    
    /**
     * Records a successful authentication event
     */
    public void recordSuccessfulLogin() {
        this.lastAccessTimestamp = LocalDateTime.now();
        this.authenticationFailureCounter = 0;
    }
    
    /**
     * Handles failed authentication attempts with lockout logic
     */
    public void recordFailedLogin() {
        this.authenticationFailureCounter = (this.authenticationFailureCounter == null ? 0 : this.authenticationFailureCounter) + 1;
        if (this.authenticationFailureCounter >= 5) {
            this.accountSuspendedFlag = true;
        }
    }
    
    /**
     * Checks if member has publishing privileges
     */
    public boolean hasPublishingRights() {
        return permissionTiers.stream().anyMatch(MembershipTier::canPublishContent);
    }
}
