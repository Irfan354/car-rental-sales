package com.arasmo.carrentalsales.carrentalsale_service.service;

import com.arasmo.carrentalsales.carrentalsale_service.dto.JwtResponse;
import com.arasmo.carrentalsales.carrentalsale_service.dto.RegisterRequest;

public interface UserService {

    JwtResponse register(RegisterRequest request);
    JwtResponse login(RegisterRequest request);
    
} 
