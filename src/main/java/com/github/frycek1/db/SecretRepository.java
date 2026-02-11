package com.github.frycek1.db;

import com.github.frycek1.model.Secret;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SecretRepository {
    private final DatabaseManager dbManager;

    public SecretRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public void save(Secret secret) {
        String sql = "INSERT INTO secrets (service, username, encrypted_password, iv) VALUES (?, ?, ?, ?)";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, secret.service());
            pstmt.setString(2, secret.username());
            pstmt.setString(3, secret.encryptedPassword());
            pstmt.setString(4, secret.iv());

            pstmt.executeUpdate();
            System.out.println("[DB] Password to service: " + secret.service() + " saved to database");

        } catch (SQLException e) {
            System.err.println("[DB ERROR] Failed to save password: " + e.getMessage());
        }
    }

    public Secret findByService(String service) {
        String sql = "SELECT * FROM secrets WHERE service = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, service);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Secret(
                            rs.getInt("id"),
                            rs.getString("service"),
                            rs.getString("username"),
                            rs.getString("encrypted_password"),
                            rs.getString("iv")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Failed to retrieve password: " + e.getMessage());
        }
        return null;
    }
}