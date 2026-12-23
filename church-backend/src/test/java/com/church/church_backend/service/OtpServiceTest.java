package com.church.church_backend.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.church.church_backend.exception.ApiException;
import com.church.church_backend.model.User;

class OtpServiceTest {

    private final OtpService otpService = new OtpService();

    @Test
    void generateOtp_shouldReturnSixDigits() {
        String otp = otpService.generateOtp();

        assertEquals(6, otp.length());
        assertTrue(otp.chars().allMatch(Character::isDigit));
    }

    @Test
    void validateOtp_shouldRejectExpiredCodes() {
        User user = new User();
        user.setOtp("123456");
        user.setOtpExpiry(LocalDateTime.now().minusMinutes(1));

        ApiException ex = assertThrows(ApiException.class, () -> otpService.validateOtp(user, "123456"));
        assertEquals("OTP expired", ex.getMessage());
    }
}
