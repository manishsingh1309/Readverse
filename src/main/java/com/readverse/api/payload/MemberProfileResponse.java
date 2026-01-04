package com.readverse.api.payload;

import com.readverse.domain.enums.MembershipTier;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Data Transfer Object for Member responses
 * Excludes sensitive authentication data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberProfileResponse {
    private Long memberId;
    private String memberHandle;
    private String emailAddress;
    private String givenName;
    private String familyName;
    private String profileNarrative;
    private String countryOfOrigin;
    private String personalWebsite;
    private Boolean accountActiveStatus;
    private Boolean identityVerifiedFlag;
    private LocalDateTime lastAccessTimestamp;
    private LocalDateTime registrationTimestamp;
    
    @Builder.Default
    private Set<MembershipTier> permissionTiers = new HashSet<>();
    
    private Integer totalPublications;
    private Integer totalCritiques;
}
