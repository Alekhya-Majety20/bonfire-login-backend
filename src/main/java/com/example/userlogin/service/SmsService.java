/*
package com.example.userlogin.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

@Service
public class SmsService {

    @Value("${twilio.account.sid}")
    private String accountSid;

    @Value("${twilio.auth.token}")
    private String authToken;

    @Value("${twilio.phone.number}")
    private String fromPhoneNumber;

    @PostConstruct
    public void init() {
        Twilio.init(accountSid, authToken);
    }

    public void sendOtpSms(String toPhoneNumber, String otp) {
        try {
            String messageBody = String.format(
                    "Your OTP verification code is: %s\n\n" +
                            "This code will expire in 10 minutes.\n" +
                            "Do not share this code with anyone.\n\n" +
                            "If you didn't request this, please ignore this message.",
                    otp
            );

            Message message = Message.creator(
                    new PhoneNumber(toPhoneNumber),
                    new PhoneNumber(fromPhoneNumber),
                    messageBody
            ).create();

            System.out.println("SMS sent successfully. SID: " + message.getSid());

        } catch (Exception e) {
            throw new RuntimeException("Failed to send SMS via Twilio: " + e.getMessage(), e);
        }
    }
}
*/
