package com.church.church_backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.church.church_backend.exception.ApiException;
import com.church.church_backend.model.User;
import com.church.church_backend.repository.UserRepository;
import com.church.church_backend.security.JwtUtil;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class ProfileService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public ProfileService(UserRepository userRepository, JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    public User getCurrentUser(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }

        String token = authHeader.substring(7);
        String email = jwtUtil.extractUsername(token);
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }

    public User updateProfile(HttpServletRequest request, String newUsername, String newEmail) {
        User user = getCurrentUser(request);

        if (newUsername != null && !newUsername.isBlank()) {
            user.setUsername(newUsername.trim());
        }

        if (newEmail != null && !newEmail.isBlank() && !newEmail.equalsIgnoreCase(user.getEmail())) {
            String normalizedEmail = newEmail.trim().toLowerCase();
            if (userRepository.existsByEmail(normalizedEmail)) {
                throw new ApiException(HttpStatus.CONFLICT, "Email already in use");
            }
            user.setEmail(normalizedEmail);
        }

        return userRepository.save(user);
    }

    @Transactional
    public void changePassword(HttpServletRequest request, String currentPassword, String newPassword) {
        User user = getCurrentUser(request);

        if (currentPassword == null || newPassword == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Current and new password are required");
        }

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }

        if (newPassword.length() < 6) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "New password must be at least 6 characters");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}
