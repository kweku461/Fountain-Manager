package com.church.church_backend.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.church.church_backend.exception.ApiException;
import com.church.church_backend.model.User;

@Service
public class OtpService {

    public String generateOtp() {
        int otp = ThreadLocalRandom.current().nextInt(100000, 999999);
        return String.valueOf(otp);
    }

    public void issueOtp(User user, Duration ttl) {
        String otp = generateOtp();
        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plus(ttl));
    }

    public void validateOtp(User user, String otp) {
        if (user.getOtp() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No OTP found");
        }

        if (user.getOtpExpiry() == null || user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "OTP expired");
        }

        if (!user.getOtp().equals(otp)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid OTP");
        }
    }

    public void clearOtp(User user) {
        user.setOtp(null);
        user.setOtpExpiry(null);
    }
}
