package com.readverse.security;

import com.readverse.domain.entity.Member;
import com.readverse.infrastructure.repository.MemberDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * Custom UserDetailsService implementation for platform member authentication
 * Loads member details and permission tiers for Spring Security
 * 
 * @author Manish Singh Chouhan
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MemberCredentialService implements UserDetailsService {
    
    private final MemberDataRepository memberRepository;
    
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        log.debug("Attempting to load member credentials for: {}", identifier);
        
        Member member = memberRepository.locateMemberByCredential(identifier)
                .orElseThrow(() -> {
                    log.warn("Member not found with identifier: {}", identifier);
                    return new UsernameNotFoundException("Invalid credentials: Member not found");
                });
        
        // Check if account is active
        if (!member.getAccountActiveStatus()) {
            log.warn("Inactive account attempted login: {}", identifier);
            throw new UsernameNotFoundException("Account is inactive");
        }
        
        // Check if account is suspended
        if (member.getAccountSuspendedFlag()) {
            log.warn("Suspended account attempted login: {}", identifier);
            throw new UsernameNotFoundException("Account is suspended due to security concerns");
        }
        
        log.info("Successfully loaded credentials for member: {}", member.getMemberHandle());
        
        return User.builder()
                .username(member.getMemberHandle())
                .password(member.getSecurityCredential())
                .authorities(mapPermissionTiersToAuthorities(member))
                .accountExpired(false)
                .accountLocked(member.getAccountSuspendedFlag())
                .credentialsExpired(false)
                .disabled(!member.getAccountActiveStatus())
                .build();
    }
    
    /**
     * Converts member permission tiers to Spring Security authorities
     */
    private Collection<? extends GrantedAuthority> mapPermissionTiersToAuthorities(Member member) {
        return member.getPermissionTiers().stream()
                .map(tier -> new SimpleGrantedAuthority("ROLE_" + tier.name()))
                .collect(Collectors.toList());
    }
    
    /**
     * Loads member entity along with UserDetails
     */
    @Transactional(readOnly = true)
    public Member loadMemberEntity(String memberHandle) {
        return memberRepository.findByMemberHandle(memberHandle)
                .orElseThrow(() -> new UsernameNotFoundException("Member not found: " + memberHandle));
    }
}
