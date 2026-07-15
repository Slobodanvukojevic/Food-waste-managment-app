package com.savemeal.backend.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthRequest {
    private String email;
    private String password;
    private String fullName;
    private String phone;
    private String role; // CUSTOMER, PARTNER, ADMIN
}
