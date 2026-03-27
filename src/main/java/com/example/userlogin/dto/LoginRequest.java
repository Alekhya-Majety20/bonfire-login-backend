package com.example.userlogin.dto;

import com.example.userlogin.enums.OtpType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    @NotBlank(message = "Username is required")
    private String username;
    
    @NotBlank(message = "Password is required")
    private String password;

    @NotBlank(message = "Mobile Number is required")
    private String phoneNumber;

    @NotNull(message = "OTP type is required")
    @Enumerated(EnumType.STRING)
    private OtpType type;
}