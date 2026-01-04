package com.readverse.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT Authentication Filter for request interception and token validation
 * Executes once per request to authenticate members via JWT tokens
 * 
 * @author Manish Singh Chouhan
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TokenValidationFilter extends OncePerRequestFilter {
    
    private final TokenAuthenticationManager tokenManager;
    private final MemberCredentialService credentialService;
    
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        
        final String authorizationHeader = request.getHeader(AUTHORIZATION_HEADER);
        
        String memberHandle = null;
        String jwtToken = null;
        
        // Extract token from Authorization header
        if (authorizationHeader != null && authorizationHeader.startsWith(BEARER_PREFIX)) {
            jwtToken = authorizationHeader.substring(BEARER_PREFIX.length());
            try {
                memberHandle = tokenManager.extractMemberHandle(jwtToken);
                log.debug("JWT token extracted for member: {}", memberHandle);
            } catch (Exception e) {
                log.error("Failed to extract member handle from token: {}", e.getMessage());
            }
        }
        
        // Validate token and set authentication
        if (memberHandle != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                UserDetails userDetails = credentialService.loadUserByUsername(memberHandle);
                
                if (tokenManager.validateTokenAuthenticity(jwtToken, userDetails)) {
                    UsernamePasswordAuthenticationToken authenticationToken = 
                        new UsernamePasswordAuthenticationToken(
                            userDetails, 
                            null, 
                            userDetails.getAuthorities()
                        );
                    
                    authenticationToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                    );
                    
                    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                    log.debug("Authentication successful for member: {}", memberHandle);
                } else {
                    log.warn("Token validation failed for member: {}", memberHandle);
                }
            } catch (Exception e) {
                log.error("Authentication error for member {}: {}", memberHandle, e.getMessage());
            }
        }
        
        filterChain.doFilter(request, response);
    }
    
    /**
     * Determines if this filter should be bypassed for specific paths
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.startsWith("/auth/") || 
               path.startsWith("/api/documentation") || 
               path.startsWith("/api/explorer") ||
               path.startsWith("/swagger-ui") ||
               path.startsWith("/v3/api-docs");
    }
}
