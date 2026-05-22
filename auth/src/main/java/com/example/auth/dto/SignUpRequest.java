package com.example.auth.dto;

import lombok.Data;

@Data
public class SignUpRequest {
    private String username;
    private String password;
    private String email;
    private String phoneNumber;
    private String Address;
}
