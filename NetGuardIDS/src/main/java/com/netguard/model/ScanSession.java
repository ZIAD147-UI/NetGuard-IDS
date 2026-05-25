/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.netguard.model;

import java.time.LocalDateTime;

/**
 * Represents one saved scan — maps to scan_sessions table.
 */
public class ScanSession {

    private int           id;
    private int           userId;
    private LocalDateTime timestamp;
    private String        protocolType;
    private String        service;
    private String        flag;
    private long          srcBytes;
    private long          dstBytes;
    private int           duration;
    private int           loggedIn;
    private int           count;
    private String        featuresJson;
    private String        mlLabel;
    private double        mlConfidence;
    private String        threatType;
    private String        severity;

    public ScanSession() {}

    // ── Getters ────────────────────────────────────
    public int           getId()           { return id; }
    public int           getUserId()       { return userId; }
    public LocalDateTime getTimestamp()    { return timestamp; }
    public String        getProtocolType() { return protocolType; }
    public String        getService()      { return service; }
    public String        getFlag()         { return flag; }
    public long          getSrcBytes()     { return srcBytes; }
    public long          getDstBytes()     { return dstBytes; }
    public int           getDuration()     { return duration; }
    public int           getLoggedIn()     { return loggedIn; }
    public int           getCount()        { return count; }
    public String        getFeaturesJson() { return featuresJson; }
    public String        getMlLabel()      { return mlLabel; }
    public double        getMlConfidence() { return mlConfidence; }
    public String        getThreatType()   { return threatType; }
    public String        getSeverity()     { return severity; }

    // ── Setters ────────────────────────────────────
    public void setId(int v)                    { this.id = v; }
    public void setUserId(int v)                { this.userId = v; }
    public void setTimestamp(LocalDateTime v)   { this.timestamp = v; }
    public void setProtocolType(String v)       { this.protocolType = v; }
    public void setService(String v)            { this.service = v; }
    public void setFlag(String v)               { this.flag = v; }
    public void setSrcBytes(long v)             { this.srcBytes = v; }
    public void setDstBytes(long v)             { this.dstBytes = v; }
    public void setDuration(int v)              { this.duration = v; }
    public void setLoggedIn(int v)              { this.loggedIn = v; }
    public void setCount(int v)                 { this.count = v; }
    public void setFeaturesJson(String v)       { this.featuresJson = v; }
    public void setMlLabel(String v)            { this.mlLabel = v; }
    public void setMlConfidence(double v)       { this.mlConfidence = v; }
    public void setThreatType(String v)         { this.threatType = v; }
    public void setSeverity(String v)           { this.severity = v; }
}
