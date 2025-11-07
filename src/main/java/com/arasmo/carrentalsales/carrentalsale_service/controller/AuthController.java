package com.arasmo.carrentalsales.carrentalsale_service.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.arasmo.carrentalsales.carrentalsale_service.dto.JwtResponse;
import com.arasmo.carrentalsales.carrentalsale_service.dto.LoginRequest;
import com.arasmo.carrentalsales.carrentalsale_service.dto.RegisterRequest;
import com.arasmo.carrentalsales.carrentalsale_service.entity.Role;
import com.arasmo.carrentalsales.carrentalsale_service.entity.User;
import com.arasmo.carrentalsales.carrentalsale_service.enums.RoleType;
import com.arasmo.carrentalsales.carrentalsale_service.repository.RoleRepository;
import com.arasmo.carrentalsales.carrentalsale_service.repository.UserRepository;
import com.arasmo.carrentalsales.carrentalsale_service.security.JwtUtil;
import com.arasmo.carrentalsales.carrentalsale_service.service.ForgotPasswordService;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ForgotPasswordService forgotPasswordService;

    // 🟢 REGISTER
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email already in use"));
        }

        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username already taken"));
        }

        RoleType roleType = request.getRole() != null ? request.getRole() : RoleType.CUSTOMER;
        Role role = roleRepository.findByRoleType(roleType)
                .orElseThrow(() -> new RuntimeException("Role not found: " + roleType));

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setMobile(request.getMobile());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setRole(role);
        user.setIsActive(true);

        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
                "message", "User registered successfully",
                "username", user.getUsername(),
                "role", roleType.name()
        ));
    }

    // 🟢 LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtUtil.generateToken(authentication);

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // ✅ Unified response for frontend
        return ResponseEntity.ok(new JwtResponse(
                "Login successful",
                token,
                "Bearer",
                user.getUsername(),
                user.getRole().getRoleType().name()
        ));
    }

  }
