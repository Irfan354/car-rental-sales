package com.arasmo.carrentalsales.carrentalsale_service.controller;

import com.arasmo.carrentalsales.carrentalsale_service.dto.ForgotPasswordRequest;
import com.arasmo.carrentalsales.carrentalsale_service.dto.ResetPasswordRequest;
import com.arasmo.carrentalsales.carrentalsale_service.repository.PasswordResetTokenRepository;
import com.arasmo.carrentalsales.carrentalsale_service.service.ForgotPasswordService;

import lombok.RequiredArgsConstructor;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class ForgotPasswordController {

    private final ForgotPasswordService forgotPasswordService;
    private final PasswordResetTokenRepository passwordResetTokenRepository;

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        forgotPasswordService.initiateReset(request.getEmail());
        return ResponseEntity.ok("Password reset link has been sent to your email.");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody ResetPasswordRequest request) {
        forgotPasswordService.resetPassword(request.getToken(), request.getNewPassword());
        return ResponseEntity.ok("Password reset successfully.");
    }

    // verify-reset-token
@GetMapping("/verify-reset-token/{token}")
    public ResponseEntity<?> verifyResetToken(@PathVariable String token) {
        try {
            boolean isValid = forgotPasswordService.validateResetToken(token);
            if (isValid) {
                return ResponseEntity.ok("Token is valid");
            } else {
                return ResponseEntity.badRequest().body("Invalid or expired token");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid token");
        }
    }

}
