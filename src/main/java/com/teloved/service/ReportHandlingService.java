package com.teloved.service;

import com.teloved.model.*;
import com.teloved.util.DatabaseConnection;
import java.sql.*;
import java.util.*;

/**
 * Modul 4 - CRUD Report Handling (Al Farezi Basir / Ares)
 * Menggunakan MySQL via JDBC
 */
public class ReportHandlingService implements CrudService<ReportHandling, String> {

    private final ProductReportService reportSvc  = new ProductReportService();
    private final ProductService       productSvc = new ProductService();

    private ReportHandling mapRow(ResultSet rs) throws SQLException {
        return new ReportHandling(
            rs.getString("handling_id"),
            rs.getString("report_id"),
            rs.getString("admin_id"),
            ReportHandling.Action.valueOf(rs.getString("action")),
            rs.getString("catatan_penindakan")
        );
    }

    private String generateHandlingId() {
        String sql = "SELECT COUNT(*) FROM report_handlings";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return "HDL" + String.format("%03d", rs.getLong(1) + 1);
        } catch (SQLException e) {
            return "HDL" + System.currentTimeMillis();
        }
    }

    // ---------------------------------------------------------------
    // CREATE
    // ---------------------------------------------------------------
    @Override
    public ReportHandling create(ReportHandling h) {
        String sql = "INSERT INTO report_handlings (handling_id, report_id, admin_id, action, catatan_penindakan) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, h.getHandlingId());
            ps.setString(2, h.getReportId());
            ps.setString(3, h.getAdminId());
            ps.setString(4, h.getAction().name());
            ps.setString(5, h.getCatatanPenindakan());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("DB Error create handling: " + e.getMessage(), e);
        }

        // Update status laporan -> SEDANG_DIPROSES
        reportSvc.updateStatus(h.getReportId(), ProductReport.ReportStatus.SEDANG_DIPROSES);

        // Jika aksi HAPUS_PRODUK → tandai produk sebagai DILAPORKAN
        if (h.getAction() == ReportHandling.Action.HAPUS_PRODUK) {
            reportSvc.findById(h.getReportId()).ifPresent(r ->
                productSvc.setStatus(r.getProductId(), "DILAPORKAN")
            );
        }
        return h;
    }

    public ReportHandling tanganiLaporan(String reportId, String adminId,
                                         ReportHandling.Action action, String catatan) {
        return create(new ReportHandling(generateHandlingId(), reportId, adminId, action, catatan));
    }

    // ---------------------------------------------------------------
    // READ
    // ---------------------------------------------------------------
    @Override
    public List<ReportHandling> findAll() {
        List<ReportHandling> list = new ArrayList<>();
        String sql = "SELECT * FROM report_handlings ORDER BY handled_at DESC";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("DB Error findAll handlings: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Optional<ReportHandling> findById(String id) {
        String sql = "SELECT * FROM report_handlings WHERE handling_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("DB Error findById handling: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public List<ReportHandling> findByReport(String reportId) {
        List<ReportHandling> list = new ArrayList<>();
        String sql = "SELECT * FROM report_handlings WHERE report_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, reportId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("DB Error findByReport: " + e.getMessage(), e);
        }
        return list;
    }

    // ---------------------------------------------------------------
    // UPDATE
    // ---------------------------------------------------------------
    @Override
    public ReportHandling update(ReportHandling updated) {
        String sql = "UPDATE report_handlings SET action=?, catatan_penindakan=? WHERE handling_id=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, updated.getAction().name());
            ps.setString(2, updated.getCatatanPenindakan());
            ps.setString(3, updated.getHandlingId());
            ps.executeUpdate();
            return updated;
        } catch (SQLException e) {
            throw new RuntimeException("DB Error update handling: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    // DELETE / SELESAIKAN
    // ---------------------------------------------------------------
    @Override
    public boolean delete(String id) {
        findById(id).ifPresent(h ->
            reportSvc.updateStatus(h.getReportId(), ProductReport.ReportStatus.SELESAI)
        );
        String sql = "DELETE FROM report_handlings WHERE handling_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("DB Error delete handling: " + e.getMessage(), e);
        }
    }

    public boolean selesaikanLaporan(String reportId) {
        return reportSvc.updateStatus(reportId, ProductReport.ReportStatus.SELESAI);
    }
}
