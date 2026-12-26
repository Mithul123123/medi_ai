package com.spring_ai.medi_ai.Model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "email_verifications")
public class EmailVerification {

    @Id
    private String email;

    private String otpHash;

    private Instant expiryTime;

    private int attempts;

    public EmailVerification() {}

    public EmailVerification(String email, String otpHash,
                             Instant expiryTime, int attempts) {
        this.email = email;
        this.otpHash = otpHash;
        this.expiryTime = expiryTime;
        this.attempts = attempts;
    }

    public String getEmail() {
        return email;
    }

    public String getOtpHash() {
        return otpHash;
    }

    public Instant getExpiryTime() {
        return expiryTime;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }
}