/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 
package com.netguard.core;

import com.netguard.model.NetworkFeatures;
import com.netguard.model.Severity;
import com.netguard.model.ThreatResult;
import com.netguard.model.ThreatType;

/**
 * Classifies threat type from raw features + ML label.
 * ML gives normal/anomaly — RuleEngine gives DoS/Probe/R2L/U2R.

 */
package com.netguard.core;

import com.netguard.model.NetworkFeatures;
import com.netguard.model.Severity;
import com.netguard.model.ThreatResult;
import com.netguard.model.ThreatType;

public class RuleEngine {

    // ── Thresholds ────────────────────────────────
    private static final double DOS_SERROR_THRESHOLD    = 0.5;
    private static final int    DOS_COUNT_THRESHOLD     = 100;
    private static final int    DOS_CRITICAL_THRESHOLD  = 400;
    private static final double PROBE_DIFF_SRV_THRESHOLD = 0.3;
    private static final int    PROBE_SRV_COUNT_THRESHOLD = 20;

    
    public ThreatResult classify(NetworkFeatures f,
                                 String mlLabel,
                                 double confidence) {

        // ── Normal ────────────────────────────────
        if ("normal".equalsIgnoreCase(mlLabel)) {
            return new ThreatResult(
                mlLabel, confidence,
                ThreatType.NORMAL, Severity.NONE,
                "Traffic appears normal"
            );
        }

        // ── DoS ───────────────────────────────────
        if (isDoS(f)) {
            Severity sev = f.getCount() > DOS_CRITICAL_THRESHOLD
                ? Severity.CRITICAL : Severity.HIGH;
            return new ThreatResult(
                mlLabel, confidence,
                ThreatType.DOS, sev,
                "High connection rate with error flags detected"
            );
        }

        // ── Probe ─────────────────────────────────
        if (isProbe(f)) {
            return new ThreatResult(
                mlLabel, confidence,
                ThreatType.PROBE, Severity.MEDIUM,
                "Multi-service scanning behavior detected"
            );
        }

        // ── R2L ───────────────────────────────────
        if (isR2L(f)) {
            Severity sev = f.getNumFailedLogins() > 3
                ? Severity.HIGH : Severity.MEDIUM;
            return new ThreatResult(
                mlLabel, confidence,
                ThreatType.R2L, sev,
                "Remote login attempt detected"
            );
        }

        // ── U2R ───────────────────────────────────
        if (isU2R(f)) {
            return new ThreatResult(
                mlLabel, confidence,
                ThreatType.U2R, Severity.HIGH,
                "Privilege escalation attempt detected"
            );
        }

        // ── Unknown Anomaly ───────────────────────
        return new ThreatResult(
            mlLabel, confidence,
            ThreatType.UNKNOWN_ANOMALY, Severity.LOW,
            "Anomaly detected — no specific rule matched"
        );
    }

    // ── Rule checks ───────────────────────────────

    private boolean isDoS(NetworkFeatures f) {
        String flag = f.getFlag().toUpperCase();
        return (flag.equals("S0") || flag.equals("REJ") || flag.equals("RSTO"))
            && f.getCount()       > DOS_COUNT_THRESHOLD
            && f.getSerrorRate()  > DOS_SERROR_THRESHOLD;
    }

    private boolean isProbe(NetworkFeatures f) {
        return f.getDiffSrvRate() > PROBE_DIFF_SRV_THRESHOLD
            && f.getSrvCount()    > PROBE_SRV_COUNT_THRESHOLD;
    }

    private boolean isR2L(NetworkFeatures f) {
        return f.getNumFailedLogins() > 0
            || f.getIsGuestLogin()    == 1;
    }

    private boolean isU2R(NetworkFeatures f) {
        return f.getNumCompromised() > 0
            && f.getHot()            > 1;
    }
}
