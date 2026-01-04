package com.readverse.api.controller;

import com.readverse.api.payload.MemberProfileResponse;
import com.readverse.api.payload.MemberRegistrationRequest;
import com.readverse.core.exception.AuthenticationFailureException;
import com.readverse.domain.entity.Member;
import com.readverse.infrastructure.repository.MemberDataRepository;
import com.readverse.security.MemberCredentialService;
import com.readverse.security.TokenAuthenticationManager;
import com.readverse.service.MemberAccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST controller for authentication and member registration
 * Handles login, registration, and token management endpoints
 * 
 * @author Manish Singh Chouhan
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class AuthenticationController {
    
    private final AuthenticationManager authenticationManager;
    private final TokenAuthenticationManager tokenManager;
    private final MemberCredentialService credentialService;
    private final MemberAccountService memberService;
    private final MemberDataRepository memberRepository;
    
    /**
     * Authenticates member and returns JWT token
     * POST /auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> authenticateMember(@RequestBody Map<String, String> credentials) {
        String identifier = credentials.get("identifier"); // username or email
        String password = credentials.get("password");
        
        log.info("Authentication attempt for identifier: {}", identifier);
        
        try {
            // Find member by credential
            Member member = memberRepository.locateMemberByCredential(identifier)
                .orElseThrow(() -> new AuthenticationFailureException("Invalid credentials provided"));
            
            // Authenticate
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(member.getMemberHandle(), password)
            );
            
            // Record successful login
            member.recordSuccessfulLogin();
            memberRepository.save(member);
            
            // Generate token
            UserDetails userDetails = credentialService.loadUserByUsername(member.getMemberHandle());
            String token = tokenManager.generateAuthenticationToken(userDetails);
            
            // Prepare response
            Map<String, Object> response = new HashMap<>();
            response.put("accessToken", token);
            response.put("tokenType", "Bearer");
            response.put("memberHandle", member.getMemberHandle());
            response.put("emailAddress", member.getEmailAddress());
            response.put("permissionTiers", member.getPermissionTiers());
            response.put("message", "Authentication successful");
            
            log.info("Authentication successful for member: {}", member.getMemberHandle());
            return ResponseEntity.ok(response);
            
        } catch (BadCredentialsException e) {
            // Record failed attempt
            memberRepository.locateMemberByCredential(identifier).ifPresent(member -> {
                member.recordFailedLogin();
                memberRepository.save(member);
            });
            
            log.warn("Authentication failed for identifier: {}", identifier);
            throw new AuthenticationFailureException("Invalid username/email or password");
        }
    }
    
    /**
     * Registers a new member account
     * POST /auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerNewMember(@Valid @RequestBody MemberRegistrationRequest request) {
        log.info("Registration request for member handle: {}", request.getMemberHandle());
        
        MemberProfileResponse profile = memberService.registerNewMember(request);
        
        // Generate welcome token
        UserDetails userDetails = credentialService.loadUserByUsername(profile.getMemberHandle());
        String token = tokenManager.generateAuthenticationToken(userDetails);
        
        Map<String, Object> response = new HashMap<>();
        response.put("accessToken", token);
        response.put("tokenType", "Bearer");
        response.put("profile", profile);
        response.put("message", "Registration successful. Welcome to ReadVerse!");
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Validates if a JWT token is still valid
     * GET /auth/validate
     */
    @GetMapping("/validate")
    public ResponseEntity<Map<String, Boolean>> validateToken(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        boolean isValid = tokenManager.isTokenStillValid(token);
        
        Map<String, Boolean> response = new HashMap<>();
        response.put("valid", isValid);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Refreshes an existing JWT token
     * POST /auth/refresh
     */
    @PostMapping("/refresh")
    public ResponseEntity<Map<String, String>> refreshAuthenticationToken(@RequestHeader("Authorization") String authHeader) {
        String oldToken = authHeader.replace("Bearer ", "");
        String memberHandle = tokenManager.extractMemberHandle(oldToken);
        
        if (tokenManager.isTokenStillValid(oldToken)) {
            UserDetails userDetails = credentialService.loadUserByUsername(memberHandle);
            String newToken = tokenManager.generateAuthenticationToken(userDetails);
            
            Map<String, String> response = new HashMap<>();
            response.put("accessToken", newToken);
            response.put("tokenType", "Bearer");
            response.put("message", "Token refreshed successfully");
            
            return ResponseEntity.ok(response);
        }
        
        throw new AuthenticationFailureException("Token has expired and cannot be refreshed");
    }
}
