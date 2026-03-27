package com.example.userlogin.service;

import com.example.userlogin.dto.JwtResponse;
import com.example.userlogin.dto.LoginRequest;
import com.example.userlogin.dto.SignupRequest;
import com.example.userlogin.enums.OtpType;
import com.example.userlogin.enums.VerificationMethod;
import com.example.userlogin.model.User;
import com.example.userlogin.repository.UserRepository;
import com.example.userlogin.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private OtpService otpService;

    @Autowired
    private Msg91WhatsappService msg91WhatsappService;
//
//    @Autowired
//    private EmailService emailService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String jwt = jwtUtil.generateToken(userDetails);
        
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return new JwtResponse(jwt, user.getId(), user.getUsername(), user.getEmail());
    }

    @Transactional
    public User registerUser(SignupRequest signupRequest) {
        if (userRepository.existsByUsername(signupRequest.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        
        if (userRepository.existsByEmail(signupRequest.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        if (userRepository.existsByEmail(signupRequest.getPhoneNumber())) {
            throw new RuntimeException("Phone Number already exists");
        }

        // Validate phone number if mobile verification selected
        if (signupRequest.getVerificationMethod() == VerificationMethod.WHATSAPP) {
            if (signupRequest.getPhoneNumber() == null || signupRequest.getPhoneNumber().isEmpty()) {
                throw new RuntimeException("Phone number is required for mobile verification");
            }
            if (userRepository.existsByPhoneNumber(signupRequest.getPhoneNumber())) {
                throw new RuntimeException("Phone number already exists");
            }
        }

        User user = new User();
        user.setUsername(signupRequest.getUsername());
        user.setEmail(signupRequest.getEmail());
        user.setPhoneNumber(signupRequest.getPhoneNumber());
        user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));
        user.setFirstName(signupRequest.getFirstName());
        user.setLastName(signupRequest.getLastName());
        user.setIsActive(false);
        user.setIsEmailVerified(false);
        user.setIsPhoneVerified(false);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        User savedUser =  userRepository.save(user);

        if(signupRequest.getVerificationMethod() == VerificationMethod.WHATSAPP) {
            otpService.generateAndSendWhatsAppOtp(
                    signupRequest.getPhoneNumber()
            );
        }
        return savedUser;
    }


    @Transactional
    public void loginWithNumber(LoginRequest loginRequest) {
        if(loginRequest.getType() == OtpType.WHATSAPP) {
            otpService.generateAndSendWhatsAppOtp(
                    loginRequest.getPhoneNumber()
            );
        }
    }


    @Transactional
    public void verifyOtp(String identifier, OtpType type, String otp) {
        // Verify OTP
        otpService.verifyOtp(identifier, type, otp);

        // Update user status based on verification type
        User user = null;
        if (type == OtpType.WHATSAPP) {
            user = userRepository.findByPhoneNumber(identifier)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            user.setIsPhoneVerified(true);
        }

        if(user != null) {
            user.setIsActive(true);
            userRepository.save(user);

//            msg91WhatsappService.sendOtpWhatsapp(user.getPhoneNumber(), otp);
        } else {
            throw new RuntimeException("User is not present");
        }
    }

    @Transactional
    public void verifyOtpWithNumber(String identifier, OtpType type, String otp) {
        // Verify OTP
        otpService.verifyOtp(identifier, type, otp);
    }

    public void resendOtp(String identifier, OtpType type) {
        User user;
        if (type == OtpType.WHATSAPP) {
            otpService.generateAndSendWhatsAppOtp(
                    identifier
            );
        }
    }

    public void verifyType(OtpType type) {
        if(type != OtpType.WHATSAPP) {
            throw new RuntimeException("Type is not supported");
        }
    }

    public void verifyMethod(VerificationMethod type) {
        if(type != VerificationMethod.WHATSAPP) {
            throw new RuntimeException("Verification Method is not supported");
        }
    }
}