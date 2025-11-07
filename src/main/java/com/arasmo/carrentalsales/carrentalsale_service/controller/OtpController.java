package com.arasmo.carrentalsales.carrentalsale_service.controller;

import com.arasmo.carrentalsales.carrentalsale_service.dto.OtpVerifyRequest;
import com.arasmo.carrentalsales.carrentalsale_service.dto.ApiResponse;
import com.arasmo.carrentalsales.carrentalsale_service.service.OtpService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/otp")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"}, allowCredentials = "true")
public class OtpController {

    private final OtpService otpService;

    public OtpController(OtpService otpService) {
        this.otpService = otpService;
    }

    // ----------- MOBILE OTP -----------
    @PostMapping("/mobile/send")
    public ResponseEntity<ApiResponse> sendMobileOtp(@RequestBody OtpVerifyRequest request) {
        ApiResponse response = otpService.sendMobileOtp(request.getMobile());
        return response.isSuccess()
                ? ResponseEntity.ok(response)
                : ResponseEntity.badRequest().body(response);
    }

    @PostMapping("/mobile/verify")
    public ResponseEntity<ApiResponse> verifyMobileOtp(@RequestBody OtpVerifyRequest request) {
        ApiResponse response = otpService.verifyMobileOtp(request.getMobile(), request.getOtp());
        return response.isSuccess()
                ? ResponseEntity.ok(response)
                : ResponseEntity.badRequest().body(response);
    }

    // ----------- EMAIL OTP -----------
    @PostMapping("/email/send")
    public ResponseEntity<ApiResponse> sendEmailOtp(@RequestBody OtpVerifyRequest request) {
        ApiResponse response = otpService.sendEmailOtp(request.getEmail());
        return response.isSuccess()
                ? ResponseEntity.ok(response)
                : ResponseEntity.badRequest().body(response);
    }

    @PostMapping("/email/verify")
    public ResponseEntity<ApiResponse> verifyEmailOtp(@RequestBody OtpVerifyRequest request) {
        ApiResponse response = otpService.verifyEmailOtp(request.getEmail(), request.getOtp());
        return response.isSuccess()
                ? ResponseEntity.ok(response)
                : ResponseEntity.badRequest().body(response);
    }
}
 