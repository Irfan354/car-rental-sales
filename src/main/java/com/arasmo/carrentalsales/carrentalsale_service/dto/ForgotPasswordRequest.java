package com.arasmo.carrentalsales.carrentalsale_service.dto;

import com.arasmo.carrentalsales.carrentalsale_service.entity.NotBlank;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ForgotPasswordRequest {
    
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

}
