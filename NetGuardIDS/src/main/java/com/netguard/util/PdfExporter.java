/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.netguard.util;

import com.netguard.model.ScanSession;
import java.io.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Exports report to PDF using plain PostScript workaround.
 * No external library needed — generates simple text-based PDF.
 */
public class PdfExporter {

    public static void export(List<ScanSession> sessions,
                              String filePath,
                              double accuracy) throws IOException {

        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {

            // Simple PDF structure
            pw.println("%PDF-1.4");
            pw.println("1 0 obj");
            pw.println("<< /Type /Catalog /Pages 2 0 R >>");
            pw.println("endobj");
            pw.println("2 0 obj");
            pw.println("<< /Type /Pages /Kids [3 0 R] /Count 1 >>");
            pw.println("endobj");

            StringBuilder content = new StringBuilder();
            content.append("BT\n");
            content.append("/F1 16 Tf\n");
            content.append("50 780 Td\n");
            content.append("(NetGuard IDS - Security Report) Tj\n");
            content.append("/F1 11 Tf\n");
            content.append("0 -30 Td\n");
            content.append("(Generated: " + LocalDateTime.now() + ") Tj\n");
            content.append("0 -20 Td\n");
            content.append("(Total Scans: " + sessions.size() + ") Tj\n");
            content.append("0 -20 Td\n");

            long threats = sessions.stream()
                    .filter(s -> "anomaly".equals(s.getMlLabel()))
                    .count();
            content.append("(Threats Detected: " + threats + ") Tj\n");
            content.append("0 -20 Td\n");
            content.append("(Model Accuracy: " + accuracy + "%) Tj\n");
            content.append("ET\n");

            String contentStr = content.toString();

            pw.println("3 0 obj");
            pw.println("<< /Type /Page /Parent 2 0 R");
            pw.println("/MediaBox [0 0 612 792]");
            pw.println("/Contents 4 0 R");
            pw.println("/Resources << /Font << /F1 << /Type /Font");
            pw.println("/Subtype /Type1 /BaseFont /Helvetica >> >> >>");
            pw.println(">>");
            pw.println("endobj");
            pw.println("4 0 obj");
            pw.println("<< /Length " + contentStr.length() + " >>");
            pw.println("stream");
            pw.print(contentStr);
            pw.println("endstream");
            pw.println("endobj");
            pw.println("xref");
            pw.println("trailer << /Size 5 /Root 1 0 R >>");
            pw.println("%%EOF");

            System.out.println("[PDF] Report exported to " + filePath);
        }
    }
}