package com.example.userlogin.utils;

import com.example.userlogin.enums.VerificationMethod;

public class AuthUtils {

    public static String getSuccessfulMessage(VerificationMethod verificationMethod) {

        switch (verificationMethod) {
            case WHATSAPP -> {
                return "Registration successful! Please check your phone for the OTP verification code.";
            }
            case EMAIL -> {
                return "Registration successful! Please check your email for the OTP verification code.";
            }
            default -> {
                return "Invalid verification method";
            }
        }
    }


    public static void verifyMethod(VerificationMethod type) {
        if(type != VerificationMethod.WHATSAPP && type != VerificationMethod.EMAIL) {
            throw new RuntimeException("Verification Method is not supported");
        }
    }
}
