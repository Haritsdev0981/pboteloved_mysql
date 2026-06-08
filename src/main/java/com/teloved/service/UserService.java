package com.teloved.service;

import com.teloved.model.*;
import com.teloved.util.DatabaseConnection;
import java.sql.*;
import java.util.*;

/**
 * Modul 1 - CRUD User (Clarissa Gita Maharani)
 * Menggunakan MySQL via JDBC
 */
public class UserService implements CrudService<User, String> {

    // ---------------------------------------------------------------
    // Helper: ResultSet -> User object (Buyer / Seller / Admin)
    // ---------------------------------------------------------------
    private User mapRow(ResultSet rs) throws SQLException {
        String id     = rs.getString("user_id");
        String name   = rs.getString("name");
        String email  = rs.getString("email");
        String pass   = rs.getString("password");
        String role   = rs.getString("role");
        String status = rs.getString("status_akun");
        String telp   = rs.getString("no_telp");
        String alamat = rs.getString("alamat");

        User user = switch (role) {
            case "SELLER" -> {
                Seller s = new Seller(id, name, email, pass);
                s.setNamaToko(rs.getString("nama_toko") != null ? rs.getString("nama_toko") : name + "'s Store");
                yield s;
            }
            case "ADMIN" -> {
                Admin a = new Admin(id, name, email, pass);
                a.setLevelAdmin(rs.getString("level_admin") != null ? rs.getString("level_admin") : "MODERATOR");
                yield a;
            }
            default -> new Buyer(id, name, email, pass);
        };

        user.setStatusAkun(status != null ? status : "ACTIVE");
        user.setNoTelp(telp != null ? telp : "");
        user.setAlamat(alamat != null ? alamat : "");
        return user;
    }

    // ---------------------------------------------------------------
    // CREATE
    // ---------------------------------------------------------------
    @Override
    public User create(User user) {
        // Cek email duplikat
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*) FROM users WHERE email = ?")) {
            ps.setString(1, user.getEmail());
            ResultSet rs = ps.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0)
                throw new IllegalArgumentException("Email sudah terdaftar: " + user.getEmail());
        } catch (SQLException e) {
            throw new RuntimeException("DB Error cek email: " + e.getMessage(), e);
        }

        String sql = "INSERT INTO users (user_id, name, email, password, role, status_akun, no_telp, alamat, nama_toko, level_admin) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getUserId());
            ps.setString(2, user.getName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPassword());
            ps.setString(5, user.getRole());
            ps.setString(6, "ACTIVE");
            ps.setString(7, user.getNoTelp());
            ps.setString(8, user.getAlamat());
            ps.setString(9, user instanceof Seller s ? s.getNamaToko() : null);
            ps.setString(10, user instanceof Admin a ? a.getLevelAdmin() : null);
            ps.executeUpdate();
            return user;
        } catch (SQLException e) {
            throw new RuntimeException("DB Error create user: " + e.getMessage(), e);
        }
    }

    public Buyer registerBuyer(String name, String email, String password) {
        String id = generateUserId("BUY");
        Buyer buyer = new Buyer(id, name, email, password);
        create(buyer);
        return buyer;
    }

    public Seller registerSeller(String name, String email, String password, String namaToko) {
        String id = generateUserId("SEL");
        Seller seller = new Seller(id, name, email, password);
        seller.setNamaToko(namaToko.isBlank() ? name + "'s Store" : namaToko);
        create(seller);
        return seller;
    }

    private String generateUserId(String prefix) {
        String sql = "SELECT COUNT(*) FROM users WHERE user_id LIKE ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            ResultSet rs = ps.executeQuery();
            rs.next();
            long count = rs.getLong(1);
            return prefix + String.format("%03d", count + 1);
        } catch (SQLException e) {
            return prefix + System.currentTimeMillis();
        }
    }

    // ---------------------------------------------------------------
    // READ
    // ---------------------------------------------------------------
    @Override
    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE status_akun != 'DELETED'";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("DB Error findAll users: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Optional<User> findById(String id) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("DB Error findById: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Optional<User> login(String email, String password) {
        String sql = "SELECT * FROM users WHERE email = ? AND password = ? AND status_akun = 'ACTIVE'";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("DB Error login: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public List<User> findByRole(String role) {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = ? AND status_akun != 'DELETED'";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, role);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("DB Error findByRole: " + e.getMessage(), e);
        }
        return list;
    }

    // ---------------------------------------------------------------
    // UPDATE
    // ---------------------------------------------------------------
    @Override
    public User update(User updated) {
        String sql = "UPDATE users SET name=?, email=?, no_telp=?, alamat=?, nama_toko=?" +
                     (updated.getPassword() != null && !updated.getPassword().isBlank()
                         ? ", password=?" : "") +
                     " WHERE user_id=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, updated.getName());
            ps.setString(2, updated.getEmail());
            ps.setString(3, updated.getNoTelp());
            ps.setString(4, updated.getAlamat());
            ps.setString(5, updated instanceof Seller s ? s.getNamaToko() : null);
            boolean hasPass = updated.getPassword() != null && !updated.getPassword().isBlank();
            if (hasPass) {
                ps.setString(6, updated.getPassword());
                ps.setString(7, updated.getUserId());
            } else {
                ps.setString(6, updated.getUserId());
            }
            ps.executeUpdate();
            return updated;
        } catch (SQLException e) {
            throw new RuntimeException("DB Error update user: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    // DELETE (soft delete)
    // ---------------------------------------------------------------
    @Override
    public boolean delete(String id) {
        return setStatus(id, "DELETED");
    }

    public boolean suspendUser(String id) {
        return setStatus(id, "SUSPENDED");
    }

    private boolean setStatus(String id, String status) {
        String sql = "UPDATE users SET status_akun = ? WHERE user_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("DB Error setStatus: " + e.getMessage(), e);
        }
    }

    public long countActive() {
        String sql = "SELECT COUNT(*) FROM users WHERE status_akun = 'ACTIVE'";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next(); return rs.getLong(1);
        } catch (SQLException e) { return 0; }
    }
}
