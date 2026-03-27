//package com.example.userlogin.service;
//
//import jakarta.annotation.PostConstruct;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//import sendinblue.ApiClient;
//import sendinblue.Configuration;
//import sendinblue.auth.ApiKeyAuth;
//import sibApi.TransactionalEmailsApi;
//import sibModel.*;
//import java.util.Arrays;
//
//@Service
//public class EmailService {
//
//    @Value("${brevo.api.key}")
//    private String brevoApiKey;
//
//    @Value("${brevo.sender.email}")
//    private String fromEmail;
//
//    @Value("${brevo.sender.name}")
//    private String fromName;
//
//    private TransactionalEmailsApi apiInstance;
//
//    @PostConstruct
//    public void init() {
//        ApiClient defaultClient = Configuration.getDefaultApiClient();
//        ApiKeyAuth apiKey = (ApiKeyAuth) defaultClient.getAuthentication("api-key");
//        apiKey.setApiKey(brevoApiKey);
//        apiInstance = new TransactionalEmailsApi();
//    }
//
//    /**
//     * Send OTP verification email
//     */
//    public void sendOtpEmail(String toEmail, String username, String otp) {
//        try {
//            SendSmtpEmailSender sender = new SendSmtpEmailSender();
//            sender.setEmail(fromEmail);
//            sender.setName(fromName);
//
//            SendSmtpEmailTo recipient = new SendSmtpEmailTo();
//            recipient.setEmail(toEmail);
//            recipient.setName(username);
//
//            SendSmtpEmail sendSmtpEmail = new SendSmtpEmail();
//            sendSmtpEmail.setSender(sender);
//            sendSmtpEmail.setTo(Arrays.asList(recipient));
//            sendSmtpEmail.setSubject("Verify Your Email - OTP Code");
//
//            // HTML Email Template
//            String htmlContent = String.format(
//                    "<!DOCTYPE html>" +
//                            "<html>" +
//                            "<head>" +
//                            "    <style>" +
//                            "        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
//                            "        .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
//                            "        .header { background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); color: white; padding: 30px; text-align: center; border-radius: 10px 10px 0 0; }" +
//                            "        .content { background: #f9f9f9; padding: 30px; border-radius: 0 0 10px 10px; }" +
//                            "        .otp-box { background: white; border: 2px dashed #667eea; padding: 20px; text-align: center; margin: 20px 0; border-radius: 8px; }" +
//                            "        .otp-code { font-size: 32px; font-weight: bold; color: #667eea; letter-spacing: 8px; }" +
//                            "        .warning { background: #fff3cd; border-left: 4px solid #ffc107; padding: 12px; margin: 20px 0; }" +
//                            "        .footer { text-align: center; margin-top: 20px; color: #666; font-size: 12px; }" +
//                            "    </style>" +
//                            "</head>" +
//                            "<body>" +
//                            "    <div class='container'>" +
//                            "        <div class='header'>" +
//                            "            <h1>Email Verification</h1>" +
//                            "        </div>" +
//                            "        <div class='content'>" +
//                            "            <p>Hi <strong>%s</strong>,</p>" +
//                            "            <p>Thank you for signing up! Please use the following OTP to verify your email address:</p>" +
//                            "            <div class='otp-box'>" +
//                            "                <div class='otp-code'>%s</div>" +
//                            "            </div>" +
//                            "            <p><strong>This code will expire in 10 minutes.</strong></p>" +
//                            "            <div class='warning'>" +
//                            "                <strong>⚠️ Security Notice:</strong> Never share this code with anyone. Our team will never ask for your OTP." +
//                            "            </div>" +
//                            "            <p>If you didn't request this verification, please ignore this email.</p>" +
//                            "        </div>" +
//                            "        <div class='footer'>" +
//                            "            <p>© 2024 Your App Name. All rights reserved.</p>" +
//                            "        </div>" +
//                            "    </div>" +
//                            "</body>" +
//                            "</html>",
//                    username, otp
//            );
//
//            sendSmtpEmail.setHtmlContent(htmlContent);
//
//            apiInstance.sendTransacEmail(sendSmtpEmail);
//            System.out.println("OTP email sent successfully to: " + toEmail);
//
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to send OTP email: " + e.getMessage(), e);
//        }
//    }
//
//    /**
//     * Send registration success email
//     */
//    public void sendRegistrationSuccessEmail(String toEmail, String username) {
//        try {
//            SendSmtpEmailSender sender = new SendSmtpEmailSender();
//            sender.setEmail(fromEmail);
//            sender.setName(fromName);
//
//            SendSmtpEmailTo recipient = new SendSmtpEmailTo();
//            recipient.setEmail(toEmail);
//            recipient.setName(username);
//
//            SendSmtpEmail sendSmtpEmail = new SendSmtpEmail();
//            sendSmtpEmail.setSender(sender);
//            sendSmtpEmail.setTo(Arrays.asList(recipient));
//            sendSmtpEmail.setSubject("Welcome! Your Account is Now Active");
//
//            String htmlContent = String.format(
//                    "<!DOCTYPE html>" +
//                            "<html>" +
//                            "<head>" +
//                            "    <style>" +
//                            "        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
//                            "        .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
//                            "        .header { background: linear-gradient(135deg, #11998e 0%%, #38ef7d 100%%); color: white; padding: 30px; text-align: center; border-radius: 10px 10px 0 0; }" +
//                            "        .content { background: #f9f9f9; padding: 30px; border-radius: 0 0 10px 10px; }" +
//                            "        .success-icon { font-size: 48px; text-align: center; margin: 20px 0; }" +
//                            "        .button { display: inline-block; background: #11998e; color: white; padding: 12px 30px; text-decoration: none; border-radius: 5px; margin: 20px 0; }" +
//                            "        .footer { text-align: center; margin-top: 20px; color: #666; font-size: 12px; }" +
//                            "    </style>" +
//                            "</head>" +
//                            "<body>" +
//                            "    <div class='container'>" +
//                            "        <div class='header'>" +
//                            "            <h1>Welcome Aboard! 🎉</h1>" +
//                            "        </div>" +
//                            "        <div class='content'>" +
//                            "            <div class='success-icon'>✅</div>" +
//                            "            <p>Hi <strong>%s</strong>,</p>" +
//                            "            <p>Congratulations! Your account has been successfully verified and is now active.</p>" +
//                            "            <p>You can now enjoy all the features of our platform.</p>" +
//                            "            <div style='text-align: center;'>" +
//                            "                <a href='#' class='button'>Get Started</a>" +
//                            "            </div>" +
//                            "            <p>If you have any questions, feel free to reach out to our support team.</p>" +
//                            "        </div>" +
//                            "        <div class='footer'>" +
//                            "            <p>© 2024 Your App Name. All rights reserved.</p>" +
//                            "        </div>" +
//                            "    </div>" +
//                            "</body>" +
//                            "</html>",
//                    username
//            );
//
//            sendSmtpEmail.setHtmlContent(htmlContent);
//
//            apiInstance.sendTransacEmail(sendSmtpEmail);
//            System.out.println("Registration success email sent to: " + toEmail);
//
//        } catch (Exception e) {
//            System.err.println("Failed to send registration success email: " + e.getMessage());
//        }
//    }
//}
