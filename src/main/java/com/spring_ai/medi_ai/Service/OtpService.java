package com.spring_ai.medi_ai.Service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.spring_ai.medi_ai.Model.EmailVerification;
import com.spring_ai.medi_ai.Repository.EmailVerificationRepo;

import jakarta.servlet.Registration;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class OtpService {

    private final EmailVerificationRepo otpRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    private final SecureRandom random = new SecureRandom();

    private static final int MAX_ATTEMPTS = 5;

    public OtpService(
            EmailVerificationRepo otpRepository,
            EmailService emailService,
            PasswordEncoder passwordEncoder) {

        this.otpRepository = otpRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    // Generate and send OTP
    public void generateAndSendOtp(String email) {

        // Generate random 6-digit OTP
        String otp = String.format("%06d",
                random.nextInt(1_000_000));

        // Hash OTP
        String otpHash = passwordEncoder.encode(otp);

        // Set expiration time (5 minutes)
        Instant expiry = Instant.now().plus(5, ChronoUnit.MINUTES);

        EmailVerification verification =
                new EmailVerification(email, otpHash, expiry, 0);

        // Store OTP information in MongoDB
        otpRepository.save(verification);

        // Send OTP through email
        try {
            emailService.sendOTP(email, otp);
        } catch (RuntimeException exception) {
            otpRepository.deleteById(email);
            throw exception;
        }
    }

    // Verify OTP
    public String verifyOtp(String email, String enteredOtp) {

        EmailVerification verification =
                otpRepository.findById(email).orElse(null);

        if (verification == null) {
            return "Invalid Registration !";
        }

        // Check expiration
        if (!Instant.now().isBefore(verification.getExpiryTime())) {
            otpRepository.deleteById(email);
            return "OTP Expired !";
        }

        // Check maximum attempts
        if (verification.getAttempts() >= MAX_ATTEMPTS) {
            otpRepository.deleteById(email);
            return "Maximum Attempts Exceeded !";
        }

        // Verify entered OTP
        if (passwordEncoder.matches(
                enteredOtp, verification.getOtpHash())) {

            // OTP successfully verified
            otpRepository.deleteById(email);

            return "Registration Successful !";
        }

        // Incorrect OTP
        verification.setAttempts(
                verification.getAttempts() + 1);

        if (verification.getAttempts() >= MAX_ATTEMPTS) {
            otpRepository.deleteById(email);
        } else {
            otpRepository.save(verification);
        }

        return "Registration Failed !";
    }
    public int getNumberOfAttempts()
    {
        return MAX_ATTEMPTS;
    }
}
