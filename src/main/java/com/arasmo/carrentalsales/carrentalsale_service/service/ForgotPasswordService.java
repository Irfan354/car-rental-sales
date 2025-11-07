package com.arasmo.carrentalsales.carrentalsale_service.service;

import com.arasmo.carrentalsales.carrentalsale_service.entity.PasswordResetToken;
import com.arasmo.carrentalsales.carrentalsale_service.entity.User;
import com.arasmo.carrentalsales.carrentalsale_service.repository.PasswordResetTokenRepository;
import com.arasmo.carrentalsales.carrentalsale_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class ForgotPasswordService {

    private final UserRepository userRepo;
    private final PasswordResetTokenRepository tokenRepo;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    public void initiateReset(String email) {
        User user = userRepo.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        // Delete existing token if present
        tokenRepo.findByUser(user).ifPresent(existingToken -> {
            tokenRepo.delete(existingToken);
            tokenRepo.flush();
        });

        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = new PasswordResetToken(null, token, user, LocalDateTime.now().plusMinutes(30));
        tokenRepo.save(resetToken);

        // Development logging
        logResetToken(email, token);

        // Attempt to send email
        sendResetEmail(user, token);
    }

    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepo.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid token"));

        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Token expired");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepo.save(user);

        tokenRepo.delete(resetToken);
        System.out.println("✅ Password reset successfully for user: " + user.getEmail());
    }

    public boolean validateResetToken(String token) {
        return tokenRepo.findByToken(token)
            .map(resetToken -> {
                boolean isValid = !resetToken.getExpiryDate().isBefore(LocalDateTime.now());
                if (!isValid) {
                    tokenRepo.delete(resetToken); // Clean up expired token
                }
                return isValid;
            })
            .orElse(false);
    }

    private void logResetToken(String email, String token) {
        System.out.println("=== PASSWORD RESET TOKEN ===");
        System.out.println("Email: " + email);
        System.out.println("Token: " + token);
        System.out.println("Reset URL: http://localhost:3000/auth/reset-password?token=" + token);
        System.out.println("============================");
    }

    private void sendResetEmail(User user, String token) {
        try {
            String link = "http://localhost:3000/auth/reset-password?token=" + token;
            String message = "Hi " + user.getFirstName() + ",\n\n"
                + "Click below to reset your CarGo account password:\n"
                + link + "\n\nThis link will expire in 30 minutes.\n\n"
                + "Regards,\nCarGo Team";

            emailService.sendEmail(user.getEmail(), "CarGo - Reset Your Password", message);
        } catch (Exception e) {
            System.out.println("⚠️ Email service not available. Token: " + token);
        }
    }
}