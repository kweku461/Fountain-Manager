package com.church.church_backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.church.church_backend.dto.AuthResponse;
import com.church.church_backend.dto.LoginRequest;
import com.church.church_backend.dto.RegisterRequest;
import com.church.church_backend.model.User;
import com.church.church_backend.repository.UserRepository;
import com.church.church_backend.security.JwtUtil;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailService emailService;

    @Mock
    private JwtUtil jwtUtil;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, jwtUtil, emailService, new BCryptPasswordEncoder(), new OtpService());
    }

    @Test
    void register_shouldCreateUserAndSendOtp() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("john@example.com");
        request.setUsername("john");
        request.setPassword("StrongPass123");
        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = authService.register(request);

        assertNotNull(result);
        assertEquals("john@example.com", result.getEmail());
        verify(emailService).sendOtp(eq("john@example.com"), anyString());
    }

    @Test
    void login_shouldReturnTokenForVerifiedUser() {
        User user = new User();
        user.setEmail("john@example.com");
        user.setPassword(new BCryptPasswordEncoder().encode("secret123"));
        user.setRole("USER");
        user.setEnabled(true);

        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken("john@example.com", "USER")).thenReturn("abc-token");

        LoginRequest request = new LoginRequest();
        request.setEmail("john@example.com");
        request.setPassword("secret123");

        AuthResponse response = authService.login(request);

        assertEquals("abc-token", response.getToken());
        assertEquals("john@example.com", response.getEmail());
        assertEquals("USER", response.getRole());
    }

    @Test
    void verifyEmail_shouldActivateUserWhenOtpMatches() {
        User user = new User();
        user.setEmail("john@example.com");
        user.setOtp("123456");
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(10));
        user.setEnabled(false);

        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));

        authService.verifyEmail("john@example.com", "123456");

        assertTrue(user.isEnabled());
        assertNull(user.getOtp());
        verify(userRepository).save(user);
    }
}
