package com.teloved.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConnection - Singleton koneksi MySQL
 * Sesuaikan DB_USER, DB_PASS, DB_NAME dengan setup MySQL kamu
 */
public class DatabaseConnection {

    // ============================================================
    //  KONFIGURASI - SESUAIKAN DENGAN MYSQL KAMU
    // ============================================================
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "teloved_db";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";   
    // ============================================================

    private static final String URL =
        "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME
        + "?useSSL=false&allowPublicKeyRetrieval=true"
        + "&serverTimezone=Asia/Jakarta"
        + "&characterEncoding=UTF-8";

    private static Connection connection;

    private DatabaseConnection() {}

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, DB_USER, DB_PASS);
                System.out.println("[DB] Koneksi MySQL berhasil: " + DB_NAME);
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL Driver tidak ditemukan: " + e.getMessage());
            }
        }
        return connection;
    }

    public static void closeConnection() {
        if (connection != null) {
            try { connection.close(); System.out.println("[DB] Koneksi ditutup."); }
            catch (SQLException e) { e.printStackTrace(); }
        }
    }

    public static boolean testConnection() {
        try {
            Connection c = getConnection();
            return c != null && !c.isClosed();
        } catch (SQLException e) {
            System.err.println("[DB] Koneksi gagal: " + e.getMessage());
            return false;
        }
    }
}
