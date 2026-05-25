/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.netguard.util;

import com.netguard.model.ScanSession;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Exports scan history to CSV file.
 */
public class CsvExporter {

    public static void export(List<ScanSession> sessions, String filePath)
            throws IOException {

        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {

            // Header
            pw.println("ID,Timestamp,Protocol,Service,Flag," +
                       "SrcBytes,DstBytes,Duration,LoggedIn,Count," +
                       "ML_Label,ML_Confidence,ThreatType,Severity");

            // Rows
            for (ScanSession s : sessions) {
                pw.printf("%d,%s,%s,%s,%s,%d,%d,%d,%d,%d,%s,%.4f,%s,%s%n",
                    s.getId(),
                    s.getTimestamp(),
                    s.getProtocolType(),
                    s.getService(),
                    s.getFlag(),
                    s.getSrcBytes(),
                    s.getDstBytes(),
                    s.getDuration(),
                    s.getLoggedIn(),
                    s.getCount(),
                    s.getMlLabel(),
                    s.getMlConfidence(),
                    s.getThreatType(),
                    s.getSeverity()
                );
            }
            System.out.println("[CSV] Exported " + sessions.size() +
                               " records to " + filePath);
        }
    }
}
