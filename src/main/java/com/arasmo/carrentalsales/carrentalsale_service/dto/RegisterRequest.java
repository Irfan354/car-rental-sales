package com.arasmo.carrentalsales.carrentalsale_service.dto;

import com.arasmo.carrentalsales.carrentalsale_service.enums.RoleType;

import lombok.Data;

@Data
public class RegisterRequest {  //at Sign up or Register we need more fields

    private String username;
    private String password;
    private String firstName;
    private String lastName;
    private String email;
    private String mobile;
    private RoleType role;

}