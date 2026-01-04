package com.readverse.api.payload;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload for member authentication
 * 
 * @author Manish Singh Chouhan
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthenticationRequest {
    
    @NotBlank(message = "Member handle is required")
    private String memberHandle;
    
    @NotBlank(message = "Password is required")
    private String securityCredential;
}
