package com.example.userlogin.controller;

import com.example.userlogin.dto.JwtResponse;
import com.example.userlogin.dto.LoginRequest;
import com.example.userlogin.dto.MessageResponse;
import com.example.userlogin.dto.SignupRequest;
import com.example.userlogin.enums.OtpType;
import com.example.userlogin.enums.VerificationMethod;
import com.example.userlogin.model.VerifyOtpRequest;
import com.example.userlogin.service.AuthService;
import com.example.userlogin.model.ResendOtpRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
//@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Authentication", description = "Authentication APIs for user registration and login")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @Operation(
            summary = "User Login",
            description = "Authenticate user with username and password. Returns JWT token on successful authentication."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully authenticated",
                    content = @Content(schema = @Schema(implementation = JwtResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid credentials",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))
            )
    })
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            JwtResponse jwtResponse = authService.authenticateUser(loginRequest);
            return ResponseEntity.ok(jwtResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: Invalid username or password"));
        }
    }

    @Operation(
            summary = "User Registration",
            description = "Register a new user account. Username and email must be unique."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "User registered successfully",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Username or email already exists",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))
            )
    })

    @PostMapping("/login-with-number")
    public ResponseEntity<?> loginWithNumber(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            authService.verifyType(loginRequest.getType());
            authService.loginWithNumber(loginRequest);

            String message = loginRequest.getType() == OtpType.WHATSAPP ?
                    "Please check your phone for the OTP verification code."
                    : "verificationMethod not supported";

            return ResponseEntity.ok(new MessageResponse(message));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }


    @Operation(
            summary = "User Registration",
            description = "Register a new user account. Username and email must be unique."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "User registered successfully",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Username or email already exists",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))
            )
    })

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signupRequest) {
        try {
            authService.verifyMethod(signupRequest.getVerificationMethod());
            authService.registerUser(signupRequest);

            String message = signupRequest.getVerificationMethod() == VerificationMethod.WHATSAPP ?
                    "Registration successful! Please check your phone for the OTP verification code."
                    : "verificationMethod not supported";

            return ResponseEntity.ok(new MessageResponse(message));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        try {
            authService.verifyType(request.getType());
            authService.verifyOtp(request.getIdentifier(), request.getType(), request.getOtp());

            String message = request.getType() == OtpType.WHATSAPP ?
                    "Phone number verified successfully! Your account is now active."
                    : "verificationMethod not supported";

            return ResponseEntity.ok(new MessageResponse(message));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    @PostMapping("/verify-otp-with-number")
    public ResponseEntity<?> verifyOtpWithNumber(@Valid @RequestBody VerifyOtpRequest request) {
        try {
            authService.verifyType(request.getType());
            authService.verifyOtpWithNumber(request.getIdentifier(), request.getType(), request.getOtp());

            String message = request.getType() == OtpType.WHATSAPP ?
                    "Phone number verified successfully! Your account is now active."
                    : "verificationMethod not supported";

            return ResponseEntity.ok(new MessageResponse(message));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<?> resendOtp(@Valid @RequestBody ResendOtpRequest request) {
        try {
            authService.verifyType(request.getType());
            authService.resendOtp(request.getIdentifier(), request.getType());

            String message = request.getType() == OtpType.WHATSAPP ?
                     "A new OTP has been sent to your phone.": "verificationMethod not supported";

            return ResponseEntity.ok(new MessageResponse(message));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }
}