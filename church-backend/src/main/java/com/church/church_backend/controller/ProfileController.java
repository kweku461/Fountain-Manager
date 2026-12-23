package com.church.church_backend.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.church.church_backend.api.ApiResponse;
import com.church.church_backend.model.User;
import com.church.church_backend.service.ProfileService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, String>>> getProfile(HttpServletRequest request) {
        User user = profileService.getCurrentUser(request);
        Map<String, String> payload = Map.of(
            "username", user.getUsername(),
            "email", user.getEmail()
        );
        return ResponseEntity.ok(ApiResponse.success(payload, "Profile loaded successfully"));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<Map<String, String>>> updateProfile(
            @RequestBody Map<String, String> body,
            HttpServletRequest request
    ) {
        User user = profileService.updateProfile(request, body.get("username"), body.get("email"));
        Map<String, String> payload = Map.of(
            "message", "Profile updated successfully",
            "username", user.getUsername(),
            "email", user.getEmail()
        );
        return ResponseEntity.ok(ApiResponse.success(payload, "Profile updated successfully"));
    }

    @PutMapping("/change-password")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @RequestBody Map<String, String> body,
            HttpServletRequest request
    ) {
        profileService.changePassword(request, body.get("currentPassword"), body.get("newPassword"));
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully", "Password changed successfully"));
    }
}