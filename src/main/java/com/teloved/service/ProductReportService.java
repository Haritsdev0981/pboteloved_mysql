package com.teloved.service;

import com.teloved.model.ProductReport;
import com.teloved.util.DatabaseConnection;
import java.sql.*;
import java.util.*;

/**
 * Modul 3 - CRUD Product Report (Aurellia Novitri Putri Rianto)
 * Menggunakan MySQL via JDBC
 */
public class ProductReportService implements CrudService<ProductReport, String> {

    private ProductReport mapRow(ResultSet rs) throws SQLException {
        ProductReport r = new ProductReport(
            rs.getString("report_id"),
            rs.getString("product_id"),
            rs.getString("buyer_id"),
            ProductReport.ReasonType.valueOf(rs.getString("reason")),
            rs.getString("description")
        );
        r.setStatus(ProductReport.ReportStatus.valueOf(rs.getString("status")));
        return r;
    }

    private String generateReportId() {
        String sql = "SELECT COUNT(*) FROM product_reports";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return "RPT" + String.format("%03d", rs.getLong(1) + 1);
        } catch (SQLException e) {
            return "RPT" + System.currentTimeMillis();
        }
    }

    // ---------------------------------------------------------------
    // CREATE
    // ---------------------------------------------------------------
    @Override
    public ProductReport create(ProductReport r) {
        // Cek duplikasi: buyer tidak boleh lapor produk yang sama dua kali saat MENUNGGU
        String checkSql = "SELECT COUNT(*) FROM product_reports WHERE product_id=? AND buyer_id=? AND status='MENUNGGU'";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(checkSql)) {
            ps.setString(1, r.getProductId());
            ps.setString(2, r.getBuyerId());
            ResultSet rs = ps.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0)
                throw new IllegalArgumentException("Kamu sudah melaporkan produk ini dan masih dalam proses.");
       } catch (SQLException e) {
    throw new RuntimeException(
        "DB Error cek duplikasi laporan: " + e.getMessage(),
        e
    );
}

        String sql = "INSERT INTO product_reports (report_id, product_id, buyer_id, reason, description, status) " +
                     "VALUES (?, ?, ?, ?, ?, 'MENUNGGU')";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getReportId());
            ps.setString(2, r.getProductId());
            ps.setString(3, r.getBuyerId());
            ps.setString(4, r.getReason().name());
            ps.setString(5, r.getDescription());
            ps.executeUpdate();
            return r;
        } catch (SQLException e) {
            throw new RuntimeException("DB Error create report: " + e.getMessage(), e);
        }
    }

    public ProductReport buatLaporan(String productId, String buyerId,
                                     ProductReport.ReasonType reason, String desc) {
        ProductReport r = new ProductReport(generateReportId(), productId, buyerId, reason, desc);
        return create(r);
    }

    // ---------------------------------------------------------------
    // READ
    // ---------------------------------------------------------------
    @Override
    public List<ProductReport> findAll() {
        List<ProductReport> list = new ArrayList<>();
        String sql = "SELECT * FROM product_reports ORDER BY created_at DESC";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("DB Error findAll reports: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Optional<ProductReport> findById(String id) {
        String sql = "SELECT * FROM product_reports WHERE report_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("DB Error findById report: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public List<ProductReport> findByBuyer(String buyerId) {
        List<ProductReport> list = new ArrayList<>();
        String sql = "SELECT * FROM product_reports WHERE buyer_id = ? ORDER BY created_at DESC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, buyerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("DB Error findByBuyer: " + e.getMessage(), e);
        }
        return list;
    }

    public List<ProductReport> findByStatus(ProductReport.ReportStatus status) {
        List<ProductReport> list = new ArrayList<>();
        String sql = "SELECT * FROM product_reports WHERE status = ? ORDER BY created_at DESC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("DB Error findByStatus: " + e.getMessage(), e);
        }
        return list;
    }

    // ---------------------------------------------------------------
    // UPDATE
    // ---------------------------------------------------------------
    @Override
    public ProductReport update(ProductReport updated) {
        // Pastikan hanya bisa edit jika status MENUNGGU
        findById(updated.getReportId()).ifPresent(r -> {
            if (r.getStatus() != ProductReport.ReportStatus.MENUNGGU)
                throw new IllegalStateException("Laporan sudah diproses, tidak bisa diedit.");
        });
        String sql = "UPDATE product_reports SET reason=?, description=? WHERE report_id=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, updated.getReason().name());
            ps.setString(2, updated.getDescription());
            ps.setString(3, updated.getReportId());
            ps.executeUpdate();
            return updated;
        } catch (SQLException e) {
            throw new RuntimeException("DB Error update report: " + e.getMessage(), e);
        }
    }

    public boolean updateStatus(String reportId, ProductReport.ReportStatus status) {
        String sql = "UPDATE product_reports SET status=?, updated_at=NOW() WHERE report_id=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, reportId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("DB Error updateStatus report: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    // DELETE
    // ---------------------------------------------------------------
    @Override
    public boolean delete(String id) {
        findById(id).ifPresent(r -> {
            if (r.getStatus() != ProductReport.ReportStatus.MENUNGGU)
                throw new IllegalStateException("Laporan yang sudah diproses tidak bisa dihapus.");
        });
        String sql = "DELETE FROM product_reports WHERE report_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("DB Error delete report: " + e.getMessage(), e);
        }
    }

    public long countAll() {
        String sql = "SELECT COUNT(*) FROM product_reports";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next(); return rs.getLong(1);
        } catch (SQLException e) { return 0; }
    }
}
