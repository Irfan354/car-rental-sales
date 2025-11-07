package com.arasmo.carrentalsales.carrentalsale_service.service;

import com.arasmo.carrentalsales.carrentalsale_service.dto.ApiResponse;
import com.arasmo.carrentalsales.carrentalsale_service.entity.User;
import com.arasmo.carrentalsales.carrentalsale_service.repository.UserRepository;
import com.arasmo.carrentalsales.carrentalsale_service.security.JwtUtil;
import com.sendgrid.*;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final UserRepository userRepository;
    private final Map<String, OtpData> otpStore = new ConcurrentHashMap<>();
    private final JwtUtil jwtUtil;

    private static class OtpData {
        String otp;
        LocalDateTime expiry;
    }

    // ------------------- Twilio Config -------------------
    @Value("${twilio.account-sid}")
    private String accountSid;

    @Value("${twilio.auth-token}")
    private String authToken;

    @Value("${twilio.phone-number}")
    private String fromNumber;

    // ------------------- SendGrid Config -------------------
    @Value("${sendgrid.api-key}")
    private String sendGridApiKey;

    @Value("${sendgrid.from-email}")
    private String fromEmail;

    // ------------------- MOBILE OTP -------------------
    public ApiResponse sendMobileOtp(String mobile) {
        try {
            String cleanedMobile = cleanMobileNumber(mobile);

            if (!isValidMobileNumber(cleanedMobile)) {
                return new ApiResponse(false, "Invalid mobile number format: " + mobile);
            }

            String otp = generateOtp();
            saveOtp(cleanedMobile, otp);

            Twilio.init(accountSid, authToken);
            Message.creator(
                    new PhoneNumber("+" + cleanedMobile),
                    new PhoneNumber(fromNumber),
                    "Your OTP is: " + otp
            ).create();

            return new ApiResponse(true, "OTP sent successfully to " + cleanedMobile);

        } catch (Exception e) {
            return new ApiResponse(false, "Failed to send OTP: " + e.getMessage());
        }
    }

    public ApiResponse verifyMobileOtp(String mobile, String otp) {
        String cleanedMobile = cleanMobileNumber(mobile);
        boolean success = verifyOtpInternal(cleanedMobile, otp, "mobile");
        return success
                ? new ApiResponse(true, "Mobile OTP verified successfully")
                : new ApiResponse(false, "Invalid or expired Mobile OTP");
    }

    // ------------------- EMAIL OTP -------------------
    public ApiResponse sendEmailOtp(String email) {
        try {
            String otp = generateOtp();
            saveOtp(email, otp);

            Email from = new Email(fromEmail);
            String subject = "Your OTP Code";
            Email to = new Email(email);
            Content content = new Content("text/plain", "Your OTP is: " + otp);
            Mail mail = new Mail(from, subject, to, content);

            SendGrid sg = new SendGrid(sendGridApiKey);
            Request request = new Request();
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());
            sg.api(request);

            return new ApiResponse(true, "OTP sent successfully to " + email);

        } catch (IOException e) {
            return new ApiResponse(false, "Failed to send OTP email: " + e.getMessage());
        }
    }

    public ApiResponse verifyEmailOtp(String email, String otp) {
        boolean success = verifyOtpInternal(email, otp, "email");
        return success
                ? new ApiResponse(true, "Email OTP verified successfully")
                : new ApiResponse(false, "Invalid or e xpired Email OTP");
    }

    // ------------------- Helpers -------------------
    private void saveOtp(String key, String otp) {
        OtpData data = new OtpData();
        data.otp = otp;
        data.expiry = LocalDateTime.now().plusMinutes(5);
        otpStore.put(key, data);
    }

    private boolean verifyOtpInternal(String key, String otp, String type) {
        if (!otpStore.containsKey(key)) return false;

        OtpData data = otpStore.get(key);
        if (data.expiry.isBefore(LocalDateTime.now())) {
            otpStore.remove(key);
            return false;
        }

        if (!data.otp.equals(otp)) return false;

        // ✅ OTP valid → update hoster flags
       // after
        User user = userRepository.findByEmail(key)
                .orElseGet(() -> userRepository.findByMobile(key).orElse(null));

            if (user != null) {
                if ("email".equalsIgnoreCase(type)) {
                    user.setEmailVerified(true);
                } else if ("mobile".equalsIgnoreCase(type)) {
                    user.setMobileVerified(true);
                }
                userRepository.save(user);
            }

        otpStore.remove(key);
        return true;
    }

    private String generateOtp() {
        return String.valueOf(100000 + new Random().nextInt(900000));
    }

    private String cleanMobileNumber(String mobile) {
        if (mobile == null) return null;
        String digitsOnly = mobile.replaceAll("\\D+", "");
        if (digitsOnly.startsWith("91") && digitsOnly.length() == 12) {
            return digitsOnly;
        }
        if (digitsOnly.length() == 10) {
            return "91" + digitsOnly;
        }
        return digitsOnly;
    }

    private boolean isValidMobileNumber(String mobile) {
        return mobile != null && mobile.matches("^91[6-9]\\d{9}$");
    }
}
