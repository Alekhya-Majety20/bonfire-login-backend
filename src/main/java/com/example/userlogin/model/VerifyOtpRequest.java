package com.example.userlogin.model;

import com.example.userlogin.enums.OtpType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class VerifyOtpRequest {
    @NotBlank(message = "Identifier is required (email or phone)")
    private String identifier; // Email or Phone Number

    @NotNull(message = "OTP type is required")
    @Enumerated(EnumType.STRING)
    private OtpType type; // EMAIL or MOBILE

    @NotBlank(message = "OTP is required")
    @Size(min = 6, max = 6, message = "OTP must be 6 digits")
    private String otp;

    // Getters and Setters
    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }

    public OtpType getType() { return type; }
    public void setType(OtpType type) { this.type = type; }

    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }
}
