package com.example.userlogin.service;

import com.example.userlogin.enums.OtpType;
import com.example.userlogin.model.Otp;
import com.example.userlogin.repository.OtpRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class OtpService {

    @Autowired
    private OtpRepository otpRepository;

//    @Autowired
//    private EmailService emailService;
//
//    @Autowired
//    private SmsService smsService;

    @Autowired
    private Msg91WhatsappService msg91WhatsappService;


    @Value("${app.otp.expiry.minutes}")
    private int otpExpiryMinutes;

    private static final int MAX_ATTEMPTS = 3;
    private static final SecureRandom random = new SecureRandom();

//    @Transactional
//    public void generateAndSendEmailOtp(String email, String username) {
//        // Delete any existing OTPs for this email
//        otpRepository.deleteByIdentifierAndType(email, OtpType.EMAIL);
//
//        // Generate 6-digit OTP
//        String otp = String.format("%06d", random.nextInt(1000000));
//
//        // Save OTP to database
//        Otp otpEntity = new Otp();
//        otpEntity.setIdentifier(email);
//        otpEntity.setType(OtpType.EMAIL);
//        otpEntity.setOtp(otp);
//        otpEntity.setExpiryTime(LocalDateTime.now().plusMinutes(otpExpiryMinutes));
//        otpEntity.setCreatedAt(LocalDateTime.now());
//        otpRepository.save(otpEntity);
//
//        // Send OTP via email
//        emailService.sendOtpEmail(email, username, otp);
//    }
//
//    @Transactional
//    public String generateAndSendMobileOtp(String phoneNumber, String username) {
//        // Delete any existing OTPs for this phone
//        otpRepository.deleteByIdentifierAndType(phoneNumber, OtpType.MOBILE);
//
//        // Generate 6-digit OTP
//        String otp = String.format("%06d", random.nextInt(1000000));
//
//        // Save OTP to database
//        Otp otpEntity = new Otp();
//        otpEntity.setIdentifier(phoneNumber);
//        otpEntity.setType(OtpType.MOBILE);
//        otpEntity.setOtp(otp);
//        otpEntity.setExpiryTime(LocalDateTime.now().plusMinutes(otpExpiryMinutes));
//        otpEntity.setCreatedAt(LocalDateTime.now());
//        otpRepository.save(otpEntity);
//
//        // Send OTP via SMS
//        smsService.sendOtpSms(phoneNumber, otp);
//
//        // Return OTP so callers can trigger additional channels (e.g., WhatsApp) if desired
//        return otp;
//    }

    @Transactional
    public void generateAndSendWhatsAppOtp(String phoneNumber) {
        // Delete any existing OTPs for this email
        otpRepository.deleteByIdentifierAndType(phoneNumber, OtpType.WHATSAPP);

        // Generate 6-digit OTP
        String otp = String.format("%06d", random.nextInt(1000000));

        // Save OTP to database
        Otp otpEntity = new Otp();
        otpEntity.setIdentifier(phoneNumber);
        otpEntity.setType(OtpType.WHATSAPP);
        otpEntity.setOtp(otp);
        otpEntity.setExpiryTime(LocalDateTime.now().plusMinutes(otpExpiryMinutes));
        otpEntity.setCreatedAt(LocalDateTime.now());
        otpRepository.save(otpEntity);

        // Send OTP via whatsapp

        try {
            msg91WhatsappService.sendOtpWhatsapp(phoneNumber, otp);
        } catch (Exception e) {
            System.err.println("Failed to send WhatsApp OTP from AuthService: " + e.getMessage());
        }
    }

    @Transactional
    public boolean verifyOtp(String identifier, OtpType type, String otp) {
        Otp otpEntity = otpRepository.findByIdentifierAndTypeAndIsVerifiedFalseOrderByCreatedAtDesc(identifier, type)
                .orElseThrow(() -> new RuntimeException("No OTP found for this " +
                        (type == OtpType.EMAIL ? "email" : "phone number")));

        // Check if OTP has expired
        if (LocalDateTime.now().isAfter(otpEntity.getExpiryTime())) {
            throw new RuntimeException("OTP has expired. Please request a new one");
        }

        // Check max attempts
        if (otpEntity.getAttemptCount() >= MAX_ATTEMPTS) {
            throw new RuntimeException("Maximum verification attempts exceeded. Please request a new OTP");
        }

        // Increment attempt count
//        otpEntity.setAttemptCount(otpEntity.getAttemptCount() + 1);
//        otpRepository.saveAndFlush(otpEntity);
        otpEntity.setAttemptCount(otpEntity.getAttemptCount() + 1);
        otpRepository.incrementAttemptCount(otpEntity.getId(), otpEntity.getAttemptCount());
         // Verify OTP
        if (!otpEntity.getOtp().equals(otp)) {
            int remainingAttempts = MAX_ATTEMPTS - otpEntity.getAttemptCount();
            throw new RuntimeException("Invalid OTP. " + remainingAttempts + " attempt(s) remaining");
        }

        // Mark as verified
        otpEntity.setIsVerified(true);
        otpRepository.save(otpEntity);

        return true;
    }
}