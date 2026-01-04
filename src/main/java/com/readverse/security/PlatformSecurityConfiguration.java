package com.readverse.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Security configuration for the Literature Analytics Platform
 * Implements JWT-based stateless authentication with role-based access control
 * 
 * @author Manish Singh Chouhan
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true)
@RequiredArgsConstructor
public class PlatformSecurityConfiguration {
    
    private final MemberCredentialService credentialService;
    private final TokenValidationFilter tokenValidationFilter;
    
    /**
     * Configures HTTP security with JWT authentication
     */
    @Bean
    public SecurityFilterChain configureSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Public endpoints
                .requestMatchers(
                    "/auth/**",
                    "/api/documentation",
                    "/api/documentation/**",
                    "/api/explorer",
                    "/api/explorer/**",
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**",
                    "/swagger-resources/**",
                    "/webjars/**"
                ).permitAll()
                
                // Publication endpoints - read access for all
                .requestMatchers(HttpMethod.GET, "/publications/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/publications/**").hasAnyRole("AUTHOR", "EDITOR", "ADMINISTRATOR")
                .requestMatchers(HttpMethod.PUT, "/publications/**").hasAnyRole("AUTHOR", "EDITOR", "ADMINISTRATOR")
                .requestMatchers(HttpMethod.DELETE, "/publications/**").hasAnyRole("EDITOR", "ADMINISTRATOR")
                
                // Critique endpoints - authenticated users can create
                .requestMatchers(HttpMethod.GET, "/critiques/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/critiques/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/critiques/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/critiques/**").authenticated()
                
                // Category endpoints - editors and admins can manage
                .requestMatchers(HttpMethod.GET, "/categories/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/categories/**").hasAnyRole("EDITOR", "ADMINISTRATOR")
                .requestMatchers(HttpMethod.PUT, "/categories/**").hasAnyRole("EDITOR", "ADMINISTRATOR")
                .requestMatchers(HttpMethod.DELETE, "/categories/**").hasRole("ADMINISTRATOR")
                
                // Member profile endpoints
                .requestMatchers(HttpMethod.GET, "/members/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/members/**").authenticated()
                
                // Administrative endpoints
                .requestMatchers("/admin/**").hasRole("ADMINISTRATOR")
                
                // All other requests require authentication
                .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(tokenValidationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
    
    /**
     * Configures CORS to allow cross-origin requests
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Accept"));
        configuration.setExposedHeaders(Arrays.asList("Authorization"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
    
    /**
     * Configures password encoder using BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
    
    /**
     * Configures authentication provider with custom UserDetailsService
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(credentialService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }
    
    /**
     * Exposes AuthenticationManager bean
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
