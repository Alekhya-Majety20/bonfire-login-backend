package com.example.userlogin.model;

import com.example.userlogin.enums.OtpType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ResendOtpRequest {
    @NotBlank(message = "Identifier is required")
    private String identifier;

    @NotNull(message = "OTP type is required")
    @Enumerated(EnumType.STRING)
    private OtpType type;

    // Getters and Setters
    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }

    public OtpType getType() { return type; }
    public void setType(OtpType type) { this.type = type; }
}