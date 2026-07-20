package com.savemeal.userservice.service;

import com.savemeal.userservice.dto.AuthRequest;
import com.savemeal.userservice.dto.AuthResponse;
import com.savemeal.userservice.exception.ResourceNotFoundException;
import com.savemeal.userservice.model.User;
import com.savemeal.userservice.model.UserPreference;
import com.savemeal.userservice.repository.UserPreferenceRepository;
import com.savemeal.userservice.repository.UserRepository;
import com.savemeal.userservice.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(AuthRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User.Role mappedRole = User.Role.CUSTOMER;
        if (request.getRole() != null) {
            try {
                mappedRole = User.Role.valueOf(request.getRole().toUpperCase());
            } catch (IllegalArgumentException e) {
                // Ignore and use customer default
            }
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .role(mappedRole)
                .build();

        User savedUser = userRepository.save(user);

        // Seed default preference
        UserPreference preference = UserPreference.builder()
                .userId(savedUser.getId())
                .notificationsEnabled(true)
                .preferredCategory("ALL")
                .build();
        userPreferenceRepository.save(preference);

        String jwtToken = jwtService.generateToken(savedUser);
        return AuthResponse.builder()
                .token(jwtToken)
                .email(savedUser.getEmail())
                .fullName(savedUser.getFullName())
                .role(savedUser.getRole().name())
                .userId(savedUser.getId())
                .build();
    }

    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        String jwtToken = jwtService.generateToken(user);
        return AuthResponse.builder()
                .token(jwtToken)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().name())
                .userId(user.getId())
                .build();
    }

    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
}
