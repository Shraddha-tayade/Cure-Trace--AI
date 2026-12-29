
package com.curetrace.cure_trace_backend.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.curetrace.cure_trace_backend.entity.Role;
import com.curetrace.cure_trace_backend.entity.User;
import com.curetrace.cure_trace_backend.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import com.curetrace.cure_trace_backend.security.JwtService;
import com.curetrace.cure_trace_backend.exception.EmailAlreadyExistsException;
import com.curetrace.cure_trace_backend.exception.PasswordMismatchException;
import lombok.AllArgsConstructor;
import com.curetrace.cure_trace_backend.dto.request.LoginRequest;
import com.curetrace.cure_trace_backend.dto.request.RegisterRequest;
import com.curetrace.cure_trace_backend.dto.response.AuthResponse;
import com.curetrace.cure_trace_backend.dto.response.UserProfileResponse;

import lombok.Data;

@Service
@AllArgsConstructor
@Data
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
private final AuthenticationManager authenticationManager;
private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {

        // Check whether email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("Email already exists");
}

        // Check password confirmation
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new PasswordMismatchException("Passwords do not match");
        }

        // Create user
        User user = new User();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        
        // Encrypt password
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Assign default role
        user.setRole(Role.USER);

        // Save user
        User savedUser = userRepository.save(user);

        return new AuthResponse(
                "Registration successful",
                null,
                null,
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getRole().name()
        );
    }

    public AuthResponse login(LoginRequest request) {

    // Step 1: Authenticate user credentials
    authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                    request.getEmail(),
                    request.getPassword()
            )
    );

    // Step 2: Fetch authenticated user
    User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new RuntimeException("User not found"));

    // Step 3: Generate JWT token
    String token = jwtService.generateToken(user.getEmail());

    // Step 4: Return response
    return new AuthResponse(
            "Login successful",
            token,
            "Bearer",
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            user.getRole().name()
    );
}

public UserProfileResponse getCurrentUser(String email) {

    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

    return new UserProfileResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            user.getRole().name(),
            user.getCreatedAt()
    );
}
}
