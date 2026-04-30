package com.example.userlogin.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@Slf4j
public class Msg91EmailService {

    @Value("${msg91.email.bulk.api.url:https://api.msg91.com/api/v5/email/bulk/}")
    private String msg91EmailBulkUrl;

    @Value("${msg91.auth.key:}")
    private String authKey;

    @Value("${msg91.email.sender.id:}")
    private String senderId;

    @Value("${msg91.email.sender.name:YourAppName}")
    private String senderName;

    @Value("${msg91.email.sender.email:noreply@yourapp.com}")
    private String senderEmail;

    @Value("${msg91.template.name:bonnfiretrader}")
    private String templateName;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Send OTP via Email to Multiple Recipients using Bulk API
     * (Similar to WhatsApp bulk implementation)
     *
     * @param recipients Map of email -> otp (e.g., {"user1@example.com": "123456", "user2@example.com": "123456"})
     */
    public void sendOtpEmailBulk(Map<String, String> recipients) {
        try {
            // Validate inputs
            validateBulkInput(recipients);

            // Build bulk request payload
            Map<String, Object> payload = buildBulkEmailPayload(recipients);

            // Create HTTP headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("authkey", authKey);

            // Serialize payload to JSON
            String json = objectMapper.writeValueAsString(payload);
            log.debug("Sending bulk OTP emails to {} recipients", recipients.size());

            // Create HTTP entity
            HttpEntity<String> request = new HttpEntity<>(json, headers);

            // Send POST request
            ResponseEntity<String> response = restTemplate.postForEntity(msg91EmailBulkUrl, request, String.class);

            // Check response status
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException(
                        "Failed to send bulk OTP emails via MSG91. HTTP status: " + response.getStatusCodeValue()
                );
            }

            log.info("Bulk OTP emails sent successfully to {} recipients", recipients.size());

        } catch (RestClientException e) {
            log.error("REST client error sending bulk OTP emails: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send bulk OTP emails via MSG91: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error sending bulk OTP emails: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send bulk OTP emails via MSG91: " + e.getMessage(), e);
        }
    }

    /**
     * Send OTP emails in bulk with custom subject
     *
     * @param recipients Map of email -> otp
     * @param subject    Custom subject line for all emails
     */
    public void sendOtpEmailBulkWithSubject(Map<String, String> recipients, String subject) {
        try {
            validateBulkInput(recipients);

            if (subject == null || subject.trim().isEmpty()) {
                throw new IllegalArgumentException("Subject cannot be empty");
            }

            Map<String, Object> payload = buildBulkEmailPayloadWithSubject(recipients, subject);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("authkey", authKey);

            String json = objectMapper.writeValueAsString(payload);
            HttpEntity<String> request = new HttpEntity<>(json, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(msg91EmailBulkUrl, request, String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException(
                        "Failed to send bulk OTP emails via MSG91. HTTP status: " + response.getStatusCodeValue()
                );
            }

            log.info("Bulk OTP emails sent successfully to {} recipients with subject: {}",
                    recipients.size(), subject);

        } catch (Exception e) {
            log.error("Error sending bulk OTP emails: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send bulk OTP emails via MSG91: " + e.getMessage(), e);
        }
    }

    /**
     * Send OTP emails to recipients in batches (for handling large recipient lists)
     * MSG91 may have limits on bulk recipients per request, so batch processing helps
     *
     * @param recipients Map of email -> otp
     * @param batchSize  Number of recipients per API call (default: 100)
     */
    public void sendOtpEmailBulkInBatches(Map<String, String> recipients, int batchSize) {
        try {
            validateBulkInput(recipients);

            if (batchSize <= 0) {
                throw new IllegalArgumentException("Batch size must be greater than 0");
            }

            List<Map.Entry<String, String>> recipientList = new ArrayList<>(recipients.entrySet());
            int totalBatches = (int) Math.ceil((double) recipientList.size() / batchSize);

            log.info("Sending {} OTP emails in {} batches of size {}",
                    recipientList.size(), totalBatches, batchSize);

            for (int i = 0; i < totalBatches; i++) {
                int start = i * batchSize;
                int end = Math.min(start + batchSize, recipientList.size());

                Map<String, String> batchRecipients = new HashMap<>();
                for (int j = start; j < end; j++) {
                    Map.Entry<String, String> entry = recipientList.get(j);
                    batchRecipients.put(entry.getKey(), entry.getValue());
                }

                try {
                    sendOtpEmailBulk(batchRecipients);
                    log.info("Batch {} of {} sent successfully ({} recipients)",
                            i + 1, totalBatches, batchRecipients.size());
                } catch (Exception e) {
                    log.error("Failed to send batch {} of {}: {}", i + 1, totalBatches, e.getMessage());
                    // Continue with next batch or rethrow based on your error handling strategy
                    throw e;
                }
            }

        } catch (Exception e) {
            log.error("Error in batch email sending: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send bulk OTP emails: " + e.getMessage(), e);
        }
    }

    /**
     * Build bulk email payload (matches WhatsApp bulk structure)
     */
    private Map<String, Object> buildBulkEmailPayload(Map<String, String> recipients) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("sender_id", senderId);
        payload.put("template_name", templateName);

        // Build recipients array with their OTPs
        List<Map<String, Object>> recipientsList = new ArrayList<>();
        for (Map.Entry<String, String> entry : recipients.entrySet()) {
            String email = entry.getKey();
            String otp = entry.getValue();

            Map<String, Object> recipientMap = new HashMap<>();
            recipientMap.put("to", email);

            // Template parameters for this recipient
            Map<String, String> templateParams = new HashMap<>();
            templateParams.put("otp", otp);
            recipientMap.put("template_params", templateParams);

            recipientsList.add(recipientMap);
        }

        payload.put("recipients", recipientsList);
        return payload;
    }

    /**
     * Build bulk email payload with custom subject and HTML body
     */
    private Map<String, Object> buildBulkEmailPayloadWithSubject(Map<String, String> recipients, String subject) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("sender_id", senderId);
        payload.put("from_name", senderName);
        payload.put("from_email", senderEmail);
        payload.put("subject", subject);

        // Build recipients array
        List<Map<String, Object>> recipientsList = new ArrayList<>();
        for (Map.Entry<String, String> entry : recipients.entrySet()) {
            String email = entry.getKey();
            String otp = entry.getValue();

            Map<String, Object> recipientMap = new HashMap<>();
            recipientMap.put("to", email);

            // Build HTML body for this recipient
            String htmlBody = buildEmailHtmlBody(otp);
            recipientMap.put("html", htmlBody);

            recipientsList.add(recipientMap);
        }

        payload.put("recipients", recipientsList);
        return payload;
    }

    /**
     * Build HTML email body with OTP
     */
    private String buildEmailHtmlBody(String otp) {
        return "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <style>\n" +
                "        body { font-family: Arial, sans-serif; background-color: #f4f4f4; }\n" +
                "        .container { max-width: 600px; margin: 0 auto; background-color: #ffffff; padding: 20px; border-radius: 8px; }\n" +
                "        .header { text-align: center; color: #333; }\n" +
                "        .otp-box { text-align: center; margin: 30px 0; }\n" +
                "        .otp-code { font-size: 32px; font-weight: bold; letter-spacing: 5px; color: #007bff; background-color: #f0f0f0; padding: 15px; border-radius: 5px; }\n" +
                "        .footer { text-align: center; color: #666; font-size: 12px; margin-top: 20px; }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"container\">\n" +
                "        <div class=\"header\">\n" +
                "            <h1>Verify Your Email</h1>\n" +
                "        </div>\n" +
                "        <p>Your One-Time Password (OTP) is:</p>\n" +
                "        <div class=\"otp-box\">\n" +
                "            <div class=\"otp-code\">" + otp + "</div>\n" +
                "        </div>\n" +
                "        <p>This OTP is valid for 10 minutes. Please do not share this code with anyone.</p>\n" +
                "        <div class=\"footer\">\n" +
                "            <p>If you did not request this OTP, please ignore this email.</p>\n" +
                "            <p>&copy; 2024 Your Company. All rights reserved.</p>\n" +
                "        </div>\n" +
                "    </div>\n" +
                "</body>\n" +
                "</html>";
    }

    /**
     * Validate bulk input parameters
     */
    private void validateBulkInput(Map<String, String> recipients) {
        if (recipients == null || recipients.isEmpty()) {
            throw new IllegalArgumentException("Recipients list cannot be empty");
        }

        for (Map.Entry<String, String> entry : recipients.entrySet()) {
            String email = entry.getKey();
            String otp = entry.getValue();

            if (email == null || email.trim().isEmpty()) {
                throw new IllegalArgumentException("Email cannot be empty");
            }

            if (otp == null || otp.trim().isEmpty()) {
                throw new IllegalArgumentException("OTP cannot be empty for email: " + email);
            }

            if (!isValidEmail(email)) {
                throw new IllegalArgumentException(
                        "Invalid email format: " + email
                );
            }

            if (!otp.trim().matches("^[0-9]{4,6}$")) {
                throw new IllegalArgumentException(
                        "Invalid OTP format for email: " + email + ". Expected 4-6 digits."
                );
            }
        }
    }

    /**
     * Validate email format using regex
     */
    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}$";
        return email.matches(emailRegex);
    }
}
