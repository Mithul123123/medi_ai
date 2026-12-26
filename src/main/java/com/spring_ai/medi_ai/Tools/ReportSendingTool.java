package com.spring_ai.medi_ai.Tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import com.spring_ai.medi_ai.Service.ReportEmailService;


public class ReportSendingTool 
{
    ReportEmailService emailService;
    String verifiedEmail;
    String pdfPath;

     public ReportSendingTool(ReportEmailService emailService,String verifiedEmail,String pdfPath) 
     {
        this.emailService = emailService;
        this.verifiedEmail = verifiedEmail;
        this.pdfPath = pdfPath;
    }
     @Tool(description = "Send the generated medical report PDF "+"to the logged-in user's verified email address.")
    public String sendMedicalReport() 
    {
        try {
            emailService.sendReport(verifiedEmail, pdfPath);
            return "Report sent successfully.";
        } catch (Exception e) {
            return "Could not send the report.";
        }
    }
}
