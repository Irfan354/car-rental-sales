package com.arasmo.carrentalsales.carrentalsale_service.dto;

import com.arasmo.carrentalsales.carrentalsale_service.entity.NotBlank;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ResetPasswordRequest {
    
    @NotBlank(message = "Token is required")
    private String token;

    @NotBlank(message = "New password is required")
    private String newPassword;

    
   
}
