package com.church.church_backend.service;

import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.church.church_backend.dto.AuthResponse;
import com.church.church_backend.dto.LoginRequest;
import com.church.church_backend.dto.RegisterRequest;
import com.church.church_backend.exception.ApiException;
import com.church.church_backend.model.User;
import com.church.church_backend.repository.UserRepository;
import com.church.church_backend.security.JwtUtil;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;

    public AuthService(UserRepository userRepository, JwtUtil jwtUtil, EmailService emailService,
            PasswordEncoder passwordEncoder, OtpService otpService) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
        this.otpService = otpService;
    }

    @Transactional
    public User register(RegisterRequest request) {
        String email = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
        }

        User user = new User();
        user.setEmail(email);
        user.setUsername(request.getUsername().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("USER");
        user.setEnabled(false);

        otpService.issueOtp(user, Duration.ofMinutes(10));
        String otp = user.getOtp();

        userRepository.save(user);
        emailService.sendOtp(user.getEmail(), otp);

        return user;
    }

    @Transactional
    public void verifyEmail(String email, String otp) {
        User user = findByEmail(email);

        otpService.validateOtp(user, otp);

        user.setEnabled(true);
        otpService.clearOtp(user);
        userRepository.save(user);
    }

    @Transactional
    public void resendOtp(String email) {
        User user = findByEmail(email);

        if (user.isEnabled()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Email already verified");
        }

        otpService.issueOtp(user, Duration.ofMinutes(10));
        String otp = user.getOtp();
        userRepository.save(user);
        emailService.sendOtp(user.getEmail(), otp);
    }

    @Transactional
    public void forgotPassword(String email) {
        User user = findByEmail(email);
        otpService.issueOtp(user, Duration.ofMinutes(10));
        String otp = user.getOtp();

        userRepository.save(user);
        emailService.sendOtp(user.getEmail(), otp);
    }

    @Transactional
    public void verifyResetOtp(String email, String otp) {
        User user = findByEmail(email);

        otpService.validateOtp(user, otp);

        otpService.clearOtp(user);
        userRepository.save(user);
    }

    @Transactional
    public void resetPassword(String email, String newPassword) {
        User user = findByEmail(email);
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.getEmail());
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Invalid email or password"));

        if (!user.isEnabled()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Email not verified");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid email or password");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());
        return new AuthResponse(token, user.getEmail(), user.getRole());
    }

    private User findByEmail(String email) {
        String normalizedEmail = normalizeEmail(email);
        return userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private String normalizeEmail(String email) {
        if (email == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Email is required");
        }
        return email.trim().toLowerCase();
    }

}
