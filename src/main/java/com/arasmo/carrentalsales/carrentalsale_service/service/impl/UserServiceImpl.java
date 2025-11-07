package com.arasmo.carrentalsales.carrentalsale_service.service.impl;


import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.arasmo.carrentalsales.carrentalsale_service.dto.JwtResponse;
import com.arasmo.carrentalsales.carrentalsale_service.dto.RegisterRequest;
import com.arasmo.carrentalsales.carrentalsale_service.entity.Role;
import com.arasmo.carrentalsales.carrentalsale_service.entity.User;
import com.arasmo.carrentalsales.carrentalsale_service.enums.RoleType;
import com.arasmo.carrentalsales.carrentalsale_service.repository.RoleRepository;
import com.arasmo.carrentalsales.carrentalsale_service.repository.UserRepository;
import com.arasmo.carrentalsales.carrentalsale_service.security.JwtUtil;
import com.arasmo.carrentalsales.carrentalsale_service.service.UserService;

import lombok.RequiredArgsConstructor;




@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Override
    public JwtResponse register(RegisterRequest request) {
        Role role = roleRepository.findByRoleType(RoleType.CUSTOMER)
                .orElseThrow(() -> new RuntimeException("Role not found"));
            User user = new User();
                user.setUsername(request.getUsername());
                user.setEmail(request.getEmail());
                user.setPassword(passwordEncoder.encode(request.getPassword()));
                user.setFirstName(request.getFirstName());
                user.setLastName(request.getLastName());
                user.setMobile(request.getMobile()); // Set mobile
                user.setMobileVerified(true);
                user.setEmailVerified(true);
                user.setIsActive(true);
        userRepository.save(user);
        return new JwtResponse("User registered successfully!");
    }

    @Override
    public JwtResponse login(RegisterRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        String token = jwtUtil.generateToken(authentication);
        return new JwtResponse(token);
    }

   


}
