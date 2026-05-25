package com.netguard.model;

/**
 * Holds all 44 KDD features — raw values from user input.
 */
public class NetworkFeatures {

    // ── Basic Traffic ──────────────────────────────
    private String protocolType  = "tcp";
    private String service       = "http";
    private String flag          = "SF";
    private double duration      = 0;
    private double srcBytes      = 0;
    private double dstBytes      = 0;
    private int    loggedIn      = 0;
    private double count         = 0;

    // ── Connection Rates ───────────────────────────
    private double srvCount         = 0;
    private double serrorRate       = 0;
    private double srvSerrorRate    = 0;
    private double rerrorRate       = 0;
    private double srvRerrorRate    = 0;
    private double sameSrvRate      = 0;
    private double diffSrvRate      = 0;
    private double srvDiffHostRate  = 0;

    // ── Destination Host ───────────────────────────
    private double dstHostCount            = 0;
    private double dstHostSrvCount         = 0;
    private double dstHostSameSrvRate      = 0;
    private double dstHostDiffSrvRate      = 0;
    private double dstHostSameSrcPortRate  = 0;
    private double dstHostSrvDiffHostRate  = 0;
    private double dstHostSerrorRate       = 0;
    private double dstHostSrvSerrorRate    = 0;
    private double dstHostRerrorRate       = 0;
    private double dstHostSrvRerrorRate    = 0;

    // ── Auth & Misc ────────────────────────────────
    private double numFailedLogins  = 0;
    private double numCompromised   = 0;
    private int    isGuestLogin     = 0;
    private double hot              = 0;
    private double wrongFragment    = 0;
    private double numAccessFiles   = 0;

    // ── Getters & Setters ──────────────────────────
    public String getProtocolType()             { return protocolType; }
    public void   setProtocolType(String v)     { this.protocolType = v; }

    public String getService()                  { return service; }
    public void   setService(String v)          { this.service = v; }

    public String getFlag()                     { return flag; }
    public void   setFlag(String v)             { this.flag = v; }

    public double getDuration()                 { return duration; }
    public void   setDuration(double v)         { this.duration = v; }

    public double getSrcBytes()                 { return srcBytes; }
    public void   setSrcBytes(double v)         { this.srcBytes = v; }

    public double getDstBytes()                 { return dstBytes; }
    public void   setDstBytes(double v)         { this.dstBytes = v; }

    public int    getLoggedIn()                 { return loggedIn; }
    public void   setLoggedIn(int v)            { this.loggedIn = v; }

    public double getCount()                    { return count; }
    public void   setCount(double v)            { this.count = v; }

    public double getSrvCount()                 { return srvCount; }
    public void   setSrvCount(double v)         { this.srvCount = v; }

    public double getSerrorRate()               { return serrorRate; }
    public void   setSerrorRate(double v)       { this.serrorRate = v; }

    public double getSrvSerrorRate()            { return srvSerrorRate; }
    public void   setSrvSerrorRate(double v)    { this.srvSerrorRate = v; }

    public double getRerrorRate()               { return rerrorRate; }
    public void   setRerrorRate(double v)       { this.rerrorRate = v; }

    public double getSrvRerrorRate()            { return srvRerrorRate; }
    public void   setSrvRerrorRate(double v)    { this.srvRerrorRate = v; }

    public double getSameSrvRate()              { return sameSrvRate; }
    public void   setSameSrvRate(double v)      { this.sameSrvRate = v; }

    public double getDiffSrvRate()              { return diffSrvRate; }
    public void   setDiffSrvRate(double v)      { this.diffSrvRate = v; }

    public double getSrvDiffHostRate()          { return srvDiffHostRate; }
    public void   setSrvDiffHostRate(double v)  { this.srvDiffHostRate = v; }

    public double getDstHostCount()             { return dstHostCount; }
    public void   setDstHostCount(double v)     { this.dstHostCount = v; }

    public double getDstHostSrvCount()          { return dstHostSrvCount; }
    public void   setDstHostSrvCount(double v)  { this.dstHostSrvCount = v; }

    public double getDstHostSameSrvRate()            { return dstHostSameSrvRate; }
    public void   setDstHostSameSrvRate(double v)    { this.dstHostSameSrvRate = v; }

    public double getDstHostDiffSrvRate()            { return dstHostDiffSrvRate; }
    public void   setDstHostDiffSrvRate(double v)    { this.dstHostDiffSrvRate = v; }

    public double getDstHostSameSrcPortRate()        { return dstHostSameSrcPortRate; }
    public void   setDstHostSameSrcPortRate(double v){ this.dstHostSameSrcPortRate = v; }

    public double getDstHostSrvDiffHostRate()        { return dstHostSrvDiffHostRate; }
    public void   setDstHostSrvDiffHostRate(double v){ this.dstHostSrvDiffHostRate = v; }

    public double getDstHostSerrorRate()             { return dstHostSerrorRate; }
    public void   setDstHostSerrorRate(double v)     { this.dstHostSerrorRate = v; }

    public double getDstHostSrvSerrorRate()          { return dstHostSrvSerrorRate; }
    public void   setDstHostSrvSerrorRate(double v)  { this.dstHostSrvSerrorRate = v; }

    public double getDstHostRerrorRate()             { return dstHostRerrorRate; }
    public void   setDstHostRerrorRate(double v)     { this.dstHostRerrorRate = v; }

    public double getDstHostSrvRerrorRate()          { return dstHostSrvRerrorRate; }
    public void   setDstHostSrvRerrorRate(double v)  { this.dstHostSrvRerrorRate = v; }

    public double getNumFailedLogins()               { return numFailedLogins; }
    public void   setNumFailedLogins(double v)       { this.numFailedLogins = v; }

    public double getNumCompromised()                { return numCompromised; }
    public void   setNumCompromised(double v)        { this.numCompromised = v; }

    public int    getIsGuestLogin()                  { return isGuestLogin; }
    public void   setIsGuestLogin(int v)             { this.isGuestLogin = v; }

    public double getHot()                           { return hot; }
    public void   setHot(double v)                   { this.hot = v; }

    public double getWrongFragment()                 { return wrongFragment; }
    public void   setWrongFragment(double v)         { this.wrongFragment = v; }

    public double getNumAccessFiles()                { return numAccessFiles; }
    public void   setNumAccessFiles(double v)        { this.numAccessFiles = v; }
}