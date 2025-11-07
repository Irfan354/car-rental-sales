package com.arasmo.carrentalsales.carrentalsale_service.dto;

import lombok.Data;

@Data
public class LoginRequest { //login requires only 2 fields

    private String username;
    private String password;
}
