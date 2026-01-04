package com.readverse.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Utility class for JWT token operations
 * Handles token generation, validation, and claims extraction
 * 
 * @author Manish Singh Chouhan
 */
@Component
@Slf4j
public class TokenAuthenticationManager {
    
    @Value("${jwt.secret.key:LiteratureAnalyticsPlatformSecureKeyForJWTTokenGeneration2026MinimumLengthRequired}")
    private String secretKey;
    
    @Value("${jwt.expiration.milliseconds:86400000}") // 24 hours default
    private Long tokenValidityDuration;
    
    private SecretKey getSigningKey() {
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
    /**
     * Generates a JWT token for authenticated member
     */
    public String generateAuthenticationToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("memberHandle", userDetails.getUsername());
        claims.put("authorities", userDetails.getAuthorities());
        
        return constructToken(claims, userDetails.getUsername());
    }
    
    /**
     * Generates a token with custom claims
     */
    public String generateTokenWithCustomClaims(Map<String, Object> customClaims, String subject) {
        return constructToken(customClaims, subject);
    }
    
    /**
     * Constructs JWT token with specified claims and expiration
     */
    private String constructToken(Map<String, Object> claims, String subject) {
        Date issuedAt = new Date(System.currentTimeMillis());
        Date expirationTime = new Date(System.currentTimeMillis() + tokenValidityDuration);
        
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(issuedAt)
                .expiration(expirationTime)
                .signWith(getSigningKey())
                .compact();
    }
    
    /**
     * Extracts member handle from token
     */
    public String extractMemberHandle(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    
    /**
     * Extracts expiration date from token
     */
    public Date extractExpirationTimestamp(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
    
    /**
     * Extracts a specific claim from token
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    
    /**
     * Extracts all claims from token
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    
    /**
     * Validates if token is expired
     */
    private Boolean isTokenExpired(String token) {
        return extractExpirationTimestamp(token).before(new Date());
    }
    
    /**
     * Validates token against user details
     */
    public Boolean validateTokenAuthenticity(String token, UserDetails userDetails) {
        try {
            final String memberHandle = extractMemberHandle(token);
            boolean isHandleMatching = memberHandle.equals(userDetails.getUsername());
            boolean isNotExpired = !isTokenExpired(token);
            
            if (isHandleMatching && isNotExpired) {
                log.debug("Token validation successful for member: {}", memberHandle);
                return true;
            } else {
                log.warn("Token validation failed for member: {}", memberHandle);
                return false;
            }
        } catch (Exception e) {
            log.error("Token validation error: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Checks if token is still valid (not expired)
     */
    public Boolean isTokenStillValid(String token) {
        try {
            return !isTokenExpired(token);
        } catch (Exception e) {
            log.error("Error checking token validity: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Extracts custom claim by key
     */
    public Object extractCustomClaim(String token, String claimKey) {
        final Claims claims = extractAllClaims(token);
        return claims.get(claimKey);
    }
}
