
package com.curetrace.cure_trace_backend.dto.response;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String message;
    private String token;
    private String tokenType;
    private UUID userId;
    private String fullName;
    private String email;
    private String role;

    
}
