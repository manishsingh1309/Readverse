package com.readverse.service;

import com.readverse.api.payload.MemberProfileResponse;
import com.readverse.api.payload.MemberRegistrationRequest;
import com.readverse.core.exception.MemberAccountExistsException;
import com.readverse.domain.entity.Member;
import com.readverse.domain.enums.MembershipTier;
import com.readverse.infrastructure.repository.MemberDataRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

/**
 * Service layer for member account management and authentication
 * Handles registration, profile management, and security operations
 * 
 * @author Manish Singh Chouhan
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MemberAccountService {
    
    private final MemberDataRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * Transforms member entity to profile response DTO
     */
    public MemberProfileResponse transformToProfileResponse(Member member) {
        if (member == null) {
            return null;
        }
        
        return MemberProfileResponse.builder()
            .memberId(member.getMemberId())
            .memberHandle(member.getMemberHandle())
            .emailAddress(member.getEmailAddress())
            .givenName(member.getGivenName())
            .familyName(member.getFamilyName())
            .profileNarrative(member.getProfileNarrative())
            .countryOfOrigin(member.getCountryOfOrigin())
            .personalWebsite(member.getPersonalWebsite())
            .accountActiveStatus(member.getAccountActiveStatus())
            .identityVerifiedFlag(member.getIdentityVerifiedFlag())
            .lastAccessTimestamp(member.getLastAccessTimestamp())
            .registrationTimestamp(member.getRegistrationTimestamp())
            .permissionTiers(member.getPermissionTiers())
            .totalPublications(member.getAuthoredPublications() != null ? 
                member.getAuthoredPublications().size() : 0)
            .totalCritiques(member.getSubmittedCritiques() != null ? 
                member.getSubmittedCritiques().size() : 0)
            .build();
    }
    
    /**
     * Registers a new member account with validation
     */
    public MemberProfileResponse registerNewMember(MemberRegistrationRequest request) {
        log.info("Registering new member with handle: {}", request.getMemberHandle());
        
        // Check for existing accounts
        if (memberRepository.existsByMemberHandle(request.getMemberHandle())) {
            throw new MemberAccountExistsException(
                "A member account with handle '" + request.getMemberHandle() + "' already exists");
        }
        
        if (memberRepository.existsByEmailAddress(request.getEmailAddress())) {
            throw new MemberAccountExistsException(
                "A member account with email '" + request.getEmailAddress() + "' already exists");
        }
        
        // Create member entity
        Set<MembershipTier> defaultTiers = new HashSet<>();
        defaultTiers.add(MembershipTier.READER);
        
        Member member = Member.builder()
            .memberHandle(request.getMemberHandle())
            .emailAddress(request.getEmailAddress())
            .securityCredential(passwordEncoder.encode(request.getSecurityCredential()))
            .givenName(request.getGivenName())
            .familyName(request.getFamilyName())
            .permissionTiers(defaultTiers)
            .accountActiveStatus(true)
            .identityVerifiedFlag(false)
            .accountSuspendedFlag(false)
            .authenticationFailureCounter(0)
            .build();
        
        Member saved = memberRepository.save(member);
        log.info("Member registered successfully with ID: {}", saved.getMemberId());
        
        return transformToProfileResponse(saved);
    }
    
    /**
     * Retrieves member profile by handle
     */
    @Transactional(readOnly = true)
    public MemberProfileResponse retrieveMemberProfile(String memberHandle) {
        Member member = memberRepository.findByMemberHandle(memberHandle)
            .orElseThrow(() -> new EntityNotFoundException("Member not found: " + memberHandle));
        
        return transformToProfileResponse(member);
    }
    
    /**
     * Retrieves member profile by ID
     */
    @Transactional(readOnly = true)
    public MemberProfileResponse retrieveMemberProfileById(Long memberId) {
        Member member = memberRepository.findById(memberId)
            .orElseThrow(() -> new EntityNotFoundException("Member not found with ID: " + memberId));
        
        return transformToProfileResponse(member);
    }
    
    /**
     * Updates member profile information
     */
    public MemberProfileResponse updateMemberProfile(String memberHandle, MemberRegistrationRequest updates) {
        Member member = memberRepository.findByMemberHandle(memberHandle)
            .orElseThrow(() -> new EntityNotFoundException("Member not found: " + memberHandle));
        
        // Update allowed fields
        if (updates.getGivenName() != null) {
            member.setGivenName(updates.getGivenName());
        }
        if (updates.getFamilyName() != null) {
            member.setFamilyName(updates.getFamilyName());
        }
        
        Member updated = memberRepository.save(member);
        log.info("Member profile updated for: {}", memberHandle);
        
        return transformToProfileResponse(updated);
    }
    
    /**
     * Grants additional permission tier to a member
     */
    public void grantPermissionTier(String memberHandle, MembershipTier tier) {
        Member member = memberRepository.findByMemberHandle(memberHandle)
            .orElseThrow(() -> new EntityNotFoundException("Member not found: " + memberHandle));
        
        member.getPermissionTiers().add(tier);
        memberRepository.save(member);
        log.info("Permission tier {} granted to member: {}", tier, memberHandle);
    }
    
    /**
     * Verifies member identity
     */
    public void verifyMemberIdentity(String memberHandle) {
        Member member = memberRepository.findByMemberHandle(memberHandle)
            .orElseThrow(() -> new EntityNotFoundException("Member not found: " + memberHandle));
        
        member.setIdentityVerifiedFlag(true);
        memberRepository.save(member);
        log.info("Member identity verified: {}", memberHandle);
    }
    
    /**
     * Suspends a member account
     */
    public void suspendMemberAccount(String memberHandle) {
        Member member = memberRepository.findByMemberHandle(memberHandle)
            .orElseThrow(() -> new EntityNotFoundException("Member not found: " + memberHandle));
        
        member.setAccountSuspendedFlag(true);
        memberRepository.save(member);
        log.warn("Member account suspended: {}", memberHandle);
    }
    
    /**
     * Reactivates a suspended account
     */
    public void reactivateMemberAccount(String memberHandle) {
        Member member = memberRepository.findByMemberHandle(memberHandle)
            .orElseThrow(() -> new EntityNotFoundException("Member not found: " + memberHandle));
        
        member.setAccountSuspendedFlag(false);
        member.setAuthenticationFailureCounter(0);
        memberRepository.save(member);
        log.info("Member account reactivated: {}", memberHandle);
    }
}
