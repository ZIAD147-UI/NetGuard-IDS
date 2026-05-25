/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.netguard.model;

/**
 * ML result + RuleEngine classification combined.
 */
public class ThreatResult {

    private String     mlLabel;
    private double     confidence;
    private ThreatType threatType;
    private Severity   severity;
    private String     reason;

    public ThreatResult() {}

    public ThreatResult(String mlLabel, double confidence,
                        ThreatType threatType, Severity severity,
                        String reason) {
        this.mlLabel    = mlLabel;
        this.confidence = confidence;
        this.threatType = threatType;
        this.severity   = severity;
        this.reason     = reason;
    }

    public String     getMlLabel()    { return mlLabel; }
    public double     getConfidence() { return confidence; }
    public ThreatType getThreatType() { return threatType; }
    public Severity   getSeverity()   { return severity; }
    public String     getReason()     { return reason; }

    public void setMlLabel(String v)       { this.mlLabel = v; }
    public void setConfidence(double v)    { this.confidence = v; }
    public void setThreatType(ThreatType v){ this.threatType = v; }
    public void setSeverity(Severity v)    { this.severity = v; }
    public void setReason(String v)        { this.reason = v; }

    public boolean isAnomaly() {
        return "anomaly".equalsIgnoreCase(mlLabel);
    }

    @Override
    public String toString() {
        return "ThreatResult{label=" + mlLabel +
               ", confidence=" + confidence +
               ", type=" + threatType +
               ", severity=" + severity + "}";
    }
}
