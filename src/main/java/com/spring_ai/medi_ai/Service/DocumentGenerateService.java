package com.spring_ai.medi_ai.Service;
import org.springframework.stereotype.Service;

import org.openpdf.text.Document;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Font;
import org.openpdf.text.pdf.PdfWriter;
import org.openpdf.text.pdf.PdfPTable;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;

@Service
public class DocumentGenerateService 
{

    public String generateReport(String username,String reportContent) throws Exception {

        // Create reports directory
        Path directory = Path.of("reports");
      
        Files.createDirectories(directory);

        // Generate unique filename
        String filename = "Medical_Report_"
                + System.currentTimeMillis() + ".pdf";

        Path filePath = directory.resolve(filename);

        // Create PDF document
        Document document = new Document(PageSize.A4);

        PdfWriter.getInstance(
                document,
                new FileOutputStream(filePath.toFile())
        );

        document.open();

        // Fonts
        Font titleFont = new Font(Font.HELVETICA, 20, Font.BOLD);
        Font headingFont = new Font(Font.HELVETICA, 14, Font.BOLD);
        Font normalFont = new Font(Font.HELVETICA, 11);

        // Report title
        Paragraph title = new Paragraph(
                "MEDICAL CONVERSATION REPORT",
                titleFont
        );

        title.setAlignment(Paragraph.ALIGN_CENTER);

        document.add(title);

        document.add(new Paragraph(" "));

        // User details
        document.add(new Paragraph("User Information", headingFont));

        PdfPTable table = new PdfPTable(2);

        table.setWidthPercentage(100);

        table.addCell("Username");
        table.addCell(username);

        table.addCell("Generated Date");
        table.addCell(
                LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                )
        );

        document.add(table);

        document.add(new Paragraph(" "));

        // Report content
        document.add(
                new Paragraph("Medical Conversation Summary", headingFont)
        );

        document.add(new Paragraph(" "));

        document.add(new Paragraph(reportContent, normalFont));

        // Disclaimer
        document.add(new Paragraph(" "));

        document.add(new Paragraph(
                "Disclaimer: This document is an AI-generated "
                + "summary of the user's conversation. "
                + "It is not a medical diagnosis or a substitute "
                + "for professional medical advice."
        ));

        document.close();

        return filePath.toAbsolutePath().toString();
    }
}
    

