package com.example.userlogin.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class Msg91WhatsappService {

    @Value("${msg91.api.url:https://api.msg91.com/api/v5/whatsapp/whatsapp-outbound-message/bulk/}")
    private String msg91Url;

    @Value("${msg91.auth.key:}")
    private String authKey;

    @Value("${msg91.integrated.number:919010702116}")
    private String integratedNumber;

    @Value("${msg91.template.name:bonnfiretrader}")
    private String templateName;

    @Value("${msg91.template.namespace:6803a2c5_d9d6_47f6_a2f4_e91d73e19c3e}")
    private String templateNamespace;

    @Value("${msg91.sender.id:}")
    private String senderId;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Send WhatsApp OTP using Template API (matches TypeScript implementation)
     *
     * @param mobile Phone number without country code (10 digits)
     * @param otp    One-time password (4-6 digits)
     */
    public void sendOtpWhatsapp(String mobile, String otp) {
        try {
            // Validate inputs
            validateInput(mobile, otp);

            // Format phone number with country code
            String toPhoneNumber = "91" + mobile;

            // Build the request payload (matches TypeScript structure)
            Map<String, Object> payload = buildTemplatePayload(toPhoneNumber, otp);

            // Create HTTP headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("authkey", authKey);

            // Serialize payload to JSON
            String json = objectMapper.writeValueAsString(payload);
            log.debug("Sending WhatsApp OTP to: {}", maskPhoneNumber(mobile));

            // Create HTTP entity
            HttpEntity<String> request = new HttpEntity<>(json, headers);

            // Send POST request
            ResponseEntity<String> response = restTemplate.postForEntity(msg91Url, request, String.class);

            // Check response status
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException(
                        "Failed to send WhatsApp via MSG91. HTTP status: " + response.getStatusCodeValue()
                );
            }

            log.info("WhatsApp OTP sent successfully to: {}", maskPhoneNumber(mobile));

        } catch (RestClientException e) {
            log.error("REST client error sending WhatsApp OTP: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send WhatsApp via MSG91: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error sending WhatsApp OTP: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send WhatsApp via MSG91: " + e.getMessage(), e);
        }
    }

    /**
     * Send WhatsApp OTP with full phone number (with country code)
     *
     * @param toPhoneNumber Full phone number with country code (e.g., 919876543210)
     * @param otp           One-time password
     */
    public void sendOtpWhatsappWithFullNumber(String toPhoneNumber, String otp) {
        try {
            validateInput(toPhoneNumber.replaceAll("^91", ""), otp);

            // Build the request payload
            Map<String, Object> payload = buildTemplatePayload(toPhoneNumber, otp);

            // Create HTTP headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("authkey", authKey);

            // Serialize and send
            String json = objectMapper.writeValueAsString(payload);
            HttpEntity<String> request = new HttpEntity<>(json, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(msg91Url, request, String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException(
                        "Failed to send WhatsApp via MSG91. HTTP status: " + response.getStatusCodeValue()
                );
            }

            log.info("WhatsApp OTP sent successfully");

        } catch (Exception e) {
            log.error("Error sending WhatsApp OTP: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send WhatsApp via MSG91: " + e.getMessage(), e);
        }
    }

    /**
     * Build template-based payload matching TypeScript structure
     */
    private Map<String, Object> buildTemplatePayload(String toPhoneNumber, String otp) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("integrated_number", integratedNumber);
        payload.put("content_type", "template");

        // Build nested payload
        Map<String, Object> innerPayload = new HashMap<>();
        innerPayload.put("messaging_product", "whatsapp");
        innerPayload.put("type", "template");

        // Build template
        Map<String, Object> template = new HashMap<>();
        template.put("name", templateName);
        template.put("namespace", templateNamespace);

        // Language configuration
        Map<String, String> language = new HashMap<>();
        language.put("code", "en");
        language.put("policy", "deterministic");
        template.put("language", language);

        // Components
        Map<String, Object> components = new HashMap<>();
        components.put("type", "text");
        components.put("value", otp);

        Map<String, Object> button = new HashMap<>();
        button.put("type", "text");
        button.put("subtype", "url");
        button.put("value", otp);

        Map<String, Object> componentMap = new HashMap<>();
        componentMap.put("body_1", components);
        componentMap.put("button_1", button);

        // to_and_components
        Map<String, Object> toAndComponent = new HashMap<>();
        toAndComponent.put("to", new String[]{toPhoneNumber});
        toAndComponent.put("components", componentMap);

        template.put("to_and_components", new Object[]{toAndComponent});

        innerPayload.put("template", template);
        payload.put("payload", innerPayload);

        return payload;
    }

    /**
     * Validate input parameters
     */
    private void validateInput(String mobile, String otp) {
        if (mobile == null || mobile.trim().isEmpty()) {
            throw new IllegalArgumentException("Mobile number cannot be empty");
        }

        if (otp == null || otp.trim().isEmpty()) {
            throw new IllegalArgumentException("OTP cannot be empty");
        }

//         Validate mobile number format (10 digits)
        if (!mobile.matches("^[0-9]{10}$")) {
            throw new IllegalArgumentException(
                    "Invalid mobile number format. Expected 10 digits without country code."
            );
        }

        // Validate OTP (4-6 digits)
        if (!otp.trim().matches("^[0-9]{4,6}$")) {
            throw new IllegalArgumentException(
                    "Invalid OTP format. Expected 4-6 digits."
            );
        }
    }

    /**
     * Mask phone number for logging (e.g., 9876543210 -> 98****3210)
     */
    private String maskPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.length() < 4) {
            return phoneNumber;
        }
        return phoneNumber.substring(0, 2) + "****" + phoneNumber.substring(phoneNumber.length() - 4);
    }
}

/**
 * Response DTO (optional - for type safety)
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
class Msg91Response {
    private String type;
    private String message;

    @JsonProperty("request_id")
    private String requestId;
}