package com.spring_ai.medi_ai.Service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService 
{
private final JavaMailSender mailSender;
public EmailService(JavaMailSender mailSender)
{
    this.mailSender=mailSender;
}

public void sendOTP(String email, String otp)
{
    SimpleMailMessage message=new SimpleMailMessage();
    message.setTo(email);
    message.setSubject("Email Verification OTP");

        message.setText(
            "Your verification OTP is: " + otp +
            "\nThis OTP expires in 1 minutes."
        );

        mailSender.send(message);

}
    
}
