/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.netguard.db;

import com.netguard.model.ScanSession;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Full CRUD on scan_sessions table.
 */
public class ScanRepository implements Repository<ScanSession> {

    private final Connection conn;

    public ScanRepository() {
        try {
            this.conn = DatabaseConnection.getInstance().getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("[ScanRepo] Connection failed: " + e.getMessage());
        }
    }

    // ── INSERT ─────────────────────────────────────
    @Override
    public void insert(ScanSession s) {
        String sql = """
            INSERT INTO scan_sessions
            (user_id, protocol_type, service, flag,
             src_bytes, dst_bytes, duration, logged_in,
             count, features_json, ml_label, ml_confidence,
             threat_type, severity)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getUserId());
            ps.setString(2, s.getProtocolType());
            ps.setString(3, s.getService());
            ps.setString(4, s.getFlag());
            ps.setLong(5, s.getSrcBytes());
            ps.setLong(6, s.getDstBytes());
            ps.setInt(7, s.getDuration());
            ps.setInt(8, s.getLoggedIn());
            ps.setInt(9, s.getCount());
            ps.setString(10, s.getFeaturesJson());
            ps.setString(11, s.getMlLabel());
            ps.setDouble(12, s.getMlConfidence());
            ps.setString(13, s.getThreatType());
            ps.setString(14, s.getSeverity());
            ps.executeUpdate();
            System.out.println("[ScanRepo] Saved scan session.");
        } catch (SQLException e) {
            System.err.println("[ScanRepo] insert: " + e.getMessage());
        }
    }

    // ── SELECT by ID ───────────────────────────────
    @Override
    public ScanSession findById(int id) {
        String sql = "SELECT * FROM scan_sessions WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            System.err.println("[ScanRepo] findById: " + e.getMessage());
        }
        return null;
    }

    // ── SELECT ALL ─────────────────────────────────
    @Override
    public List<ScanSession> findAll() {
        List<ScanSession> list = new ArrayList<>();
        String sql = "SELECT * FROM scan_sessions ORDER BY timestamp DESC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[ScanRepo] findAll: " + e.getMessage());
        }
        return list;
    }

    // ── SELECT with filters ────────────────────────
    public List<ScanSession> findByLabel(String label) {
        List<ScanSession> list = new ArrayList<>();
        String sql = "SELECT * FROM scan_sessions WHERE ml_label=? ORDER BY timestamp DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, label);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[ScanRepo] findByLabel: " + e.getMessage());
        }
        return list;
    }

    public List<ScanSession> findRecent(int limit) {
        List<ScanSession> list = new ArrayList<>();
        String sql = "SELECT * FROM scan_sessions ORDER BY timestamp DESC LIMIT ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[ScanRepo] findRecent: " + e.getMessage());
        }
        return list;
    }

    public int getTotalCount() {
        String sql = "SELECT COUNT(*) FROM scan_sessions";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[ScanRepo] getTotalCount: " + e.getMessage());
        }
        return 0;
    }

    public int getThreatsCount() {
        String sql = "SELECT COUNT(*) FROM scan_sessions WHERE ml_label='anomaly'";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[ScanRepo] getThreatsCount: " + e.getMessage());
        }
        return 0;
    }

    // ── UPDATE ─────────────────────────────────────
    @Override
    public void update(ScanSession s) {
        String sql = """
            UPDATE scan_sessions
            SET ml_label=?, ml_confidence=?, threat_type=?, severity=?
            WHERE id=?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getMlLabel());
            ps.setDouble(2, s.getMlConfidence());
            ps.setString(3, s.getThreatType());
            ps.setString(4, s.getSeverity());
            ps.setInt(5, s.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[ScanRepo] update: " + e.getMessage());
        }
    }

    // ── DELETE ─────────────────────────────────────
    @Override
    public void delete(int id) {
        String sql = "DELETE FROM scan_sessions WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[ScanRepo] delete: " + e.getMessage());
        }
    }

    // ── Map ResultSet to ScanSession ───────────────
    private ScanSession mapRow(ResultSet rs) throws SQLException {
        ScanSession s = new ScanSession();
        s.setId(rs.getInt("id"));
        s.setUserId(rs.getInt("user_id"));
        s.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
        s.setProtocolType(rs.getString("protocol_type"));
        s.setService(rs.getString("service"));
        s.setFlag(rs.getString("flag"));
        s.setSrcBytes(rs.getLong("src_bytes"));
        s.setDstBytes(rs.getLong("dst_bytes"));
        s.setDuration(rs.getInt("duration"));
        s.setLoggedIn(rs.getInt("logged_in"));
        s.setCount(rs.getInt("count"));
        s.setFeaturesJson(rs.getString("features_json"));
        s.setMlLabel(rs.getString("ml_label"));
        s.setMlConfidence(rs.getDouble("ml_confidence"));
        s.setThreatType(rs.getString("threat_type"));
        s.setSeverity(rs.getString("severity"));
        return s;
    }
}