package com.teloved.service;

import com.teloved.model.Product;
import com.teloved.util.DatabaseConnection;
import java.sql.*;
import java.util.*;

/**
 * Modul 2 - CRUD Product (Harits)
 * Menggunakan MySQL via JDBC
 */
public class ProductService implements CrudService<Product, String> {

    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product(
            rs.getString("product_id"),
            rs.getString("product_name"),
            rs.getDouble("price"),
            rs.getString("description"),
            rs.getString("category"),
            Product.Condition.valueOf(rs.getString("condition_type")),
            rs.getString("seller_id")
        );
        p.setStatus(Product.Status.valueOf(rs.getString("status")));
        p.setImage(rs.getString("image") != null ? rs.getString("image") : "");
        // createdAt sudah dihandle konstruktor, tapi kita override dari DB
        return p;
    }

    private String generateProductId() {
        String sql = "SELECT COUNT(*) FROM products";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return "PRD" + String.format("%03d", rs.getLong(1) + 1);
        } catch (SQLException e) {
            return "PRD" + System.currentTimeMillis();
        }
    }

    // ---------------------------------------------------------------
    // CREATE
    // ---------------------------------------------------------------
    @Override
    public Product create(Product p) {
        if (p.getProductName() == null || p.getProductName().isBlank())
            throw new IllegalArgumentException("Nama produk tidak boleh kosong");
        if (p.getPrice() <= 0)
            throw new IllegalArgumentException("Harga harus lebih dari 0");

        String sql = "INSERT INTO products (product_id, product_name, price, description, " +
                     "category, condition_type, status, image, seller_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getProductId());
            ps.setString(2, p.getProductName());
            ps.setDouble(3, p.getPrice());
            ps.setString(4, p.getDescription());
            ps.setString(5, p.getCategory());
            ps.setString(6, p.getCondition().name());
            ps.setString(7, p.getStatus().name());
            ps.setString(8, p.getImage());
            ps.setString(9, p.getSellerId());
            ps.executeUpdate();
            return p;
        } catch (SQLException e) {
            throw new RuntimeException("DB Error create product: " + e.getMessage(), e);
        }
    }

    public Product tambahProduk(String name, double price, String desc,
                                String category, Product.Condition condition, String sellerId) {
        Product p = new Product(generateProductId(), name, price, desc, category, condition, sellerId);
        return create(p);
    }

    // ---------------------------------------------------------------
    // READ
    // ---------------------------------------------------------------
    @Override
    public List<Product> findAll() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE status != 'DIHAPUS' ORDER BY created_at DESC";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("DB Error findAll products: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Product> findAllAktif() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE status = 'AKTIF' ORDER BY created_at DESC";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("DB Error findAllAktif: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Optional<Product> findById(String id) {
        String sql = "SELECT * FROM products WHERE product_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("DB Error findById product: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public List<Product> findBySeller(String sellerId) {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE seller_id = ? AND status != 'DIHAPUS' ORDER BY created_at DESC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sellerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("DB Error findBySeller: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Product> search(String keyword) {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE status = 'AKTIF' AND " +
                     "(product_name LIKE ? OR description LIKE ? OR category LIKE ?) " +
                     "ORDER BY created_at DESC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw); ps.setString(2, kw); ps.setString(3, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("DB Error search products: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Product> findByCategory(String category) {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE status = 'AKTIF' AND category = ? ORDER BY created_at DESC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, category);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("DB Error findByCategory: " + e.getMessage(), e);
        }
        return list;
    }

    // ---------------------------------------------------------------
    // UPDATE
    // ---------------------------------------------------------------
    @Override
    public Product update(Product p) {
        String sql = "UPDATE products SET product_name=?, price=?, description=?, " +
                     "category=?, condition_type=?, image=? WHERE product_id=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getProductName());
            ps.setDouble(2, p.getPrice());
            ps.setString(3, p.getDescription());
            ps.setString(4, p.getCategory());
            ps.setString(5, p.getCondition().name());
            ps.setString(6, p.getImage());
            ps.setString(7, p.getProductId());
            ps.executeUpdate();
            return p;
        } catch (SQLException e) {
            throw new RuntimeException("DB Error update product: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    // DELETE (soft delete)
    // ---------------------------------------------------------------
    @Override
    public boolean delete(String id) {
        return setStatus(id, "DIHAPUS");
    }

    public boolean setStatus(String id, String status) {
        String sql = "UPDATE products SET status = ? WHERE product_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("DB Error setStatus product: " + e.getMessage(), e);
        }
    }

    public long countAktif() {
        String sql = "SELECT COUNT(*) FROM products WHERE status = 'AKTIF'";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next(); return rs.getLong(1);
        } catch (SQLException e) { return 0; }
    }
}
