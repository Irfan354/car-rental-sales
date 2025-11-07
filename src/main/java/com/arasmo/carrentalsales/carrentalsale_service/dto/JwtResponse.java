package com.arasmo.carrentalsales.carrentalsale_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
// GOOD - Only what's needed for authentication - which come in response after login
public class JwtResponse {

    private String message; //general message 
    private String token;    // For API calls - jwt token
    private String type;     // For header construction  
    private String username; // For UI display - user's - username
    private String role;     // For client-side authorization - who? - admin, hoster,..

    // Convenience constructor for message-only
    public JwtResponse(String message) {
        this.message = message;
    }

}