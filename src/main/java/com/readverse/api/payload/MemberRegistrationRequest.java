package com.readverse.api.payload;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload for new member registration
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberRegistrationRequest {
    
    @NotBlank(message = "Member handle is required")
    @Size(min = 3, max = 120, message = "Member handle must be between 3 and 120 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Member handle can only contain letters, numbers, and underscores")
    private String memberHandle;
    
    @NotBlank(message = "Email address is required")
    @Email(message = "Email address must be valid")
    @Size(max = 280, message = "Email address cannot exceed 280 characters")
    private String emailAddress;
    
    @NotBlank(message = "Security credential is required")
    @Size(min = 8, max = 50, message = "Security credential must be between 8 and 50 characters")
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=]).*$", 
             message = "Security credential must contain at least one digit, one lowercase, one uppercase, and one special character")
    private String securityCredential;
    
    @Size(max = 120, message = "Given name cannot exceed 120 characters")
    private String givenName;
    
    @Size(max = 120, message = "Family name cannot exceed 120 characters")
    private String familyName;
}
