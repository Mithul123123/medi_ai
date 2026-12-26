package com.spring_ai.medi_ai.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class ReportEmailService {

    private final JavaMailSender mailSender;

    public ReportEmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendReport(String email, String pdfPath)
            throws MessagingException {

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(
                message, true, StandardCharsets.UTF_8.name());

        helper.setTo(email);
        helper.setSubject("Your MediAI report");
        helper.setText("Your report is attached as a PDF.");

        FileSystemResource pdf = new FileSystemResource(pdfPath);
        helper.addAttachment(pdf.getFilename(), pdf);

        mailSender.send(message);
    }
}
