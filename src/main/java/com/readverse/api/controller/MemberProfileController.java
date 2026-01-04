package com.readverse.api.controller;

import com.readverse.api.payload.MemberProfileResponse;
import com.readverse.service.MemberAccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for member profile management
 * Handles profile viewing and updates
 * 
 * @author Manish Singh Chouhan
 */
@RestController
@RequestMapping("/members")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class MemberProfileController {
    
    private final MemberAccountService memberService;
    
    /**
     * Retrieves the authenticated member's profile
     * GET /members/me
     */
    @GetMapping("/me")
    public ResponseEntity<MemberProfileResponse> getMyProfile(@AuthenticationPrincipal UserDetails userDetails) {
        log.debug("Fetching profile for authenticated member: {}", userDetails.getUsername());
        MemberProfileResponse profile = memberService.retrieveMemberProfile(userDetails.getUsername());
        return ResponseEntity.ok(profile);
    }
    
    /**
     * Retrieves a member profile by ID
     * GET /members/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<MemberProfileResponse> getMemberProfileById(@PathVariable Long id) {
        log.debug("Fetching member profile by ID: {}", id);
        MemberProfileResponse profile = memberService.retrieveMemberProfileById(id);
        return ResponseEntity.ok(profile);
    }
    
    /**
     * Retrieves a member profile by handle
     * GET /members/handle/{handle}
     */
    @GetMapping("/handle/{handle}")
    public ResponseEntity<MemberProfileResponse> getMemberProfileByHandle(@PathVariable String handle) {
        log.debug("Fetching member profile by handle: {}", handle);
        MemberProfileResponse profile = memberService.retrieveMemberProfile(handle);
        return ResponseEntity.ok(profile);
    }
}
