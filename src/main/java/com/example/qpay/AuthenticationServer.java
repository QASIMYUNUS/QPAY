package com.example.qpay;

import java.sql.*;
import java.util.Scanner;

public class AuthenticationServer {

    private static User currentUser;

    public static User login(String username, String password,
                             String role) throws SQLException {

        currentUser = null;

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Enter username and password.");
        }

        String sql = "SELECT * FROM users WHERE username = ? AND role = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            ps.setString(2, role);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next() && PasswordHandler.verifyPassword(
                        password, rs.getString("password_hash"))) {

                    currentUser = new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("role"),
                            rs.getInt("customer_id")
                    );

                    return currentUser;
                }
            }
        }

        throw new IllegalArgumentException(
                "Invalid username, password or role.");
    }

    public static User getCurrentUser() {

        if (currentUser == null) {
            throw new IllegalStateException("Please log in first.");
        }

        return currentUser;
    }

    public static void logout() {
        currentUser = null;
    }

    public static void changePassword(String oldPassword,
                                      String newPassword)
            throws SQLException {

        User user = getCurrentUser();

        String select = "SELECT password_hash FROM users WHERE id = ?";

        String update = "UPDATE users SET password_hash = ? "
                + "WHERE id = ? AND password_hash = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(select)) {

            ps.setInt(1, user.getId());

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new IllegalArgumentException(
                            "User not found.");
                }

                String oldHash = rs.getString("password_hash");

                if (!PasswordHandler.verifyPassword(oldPassword, oldHash)) {
                    throw new IllegalArgumentException(
                            "Incorrect current password.");
                }

                String newHash = PasswordHandler.hashPassword(newPassword);

                try (PreparedStatement updatePs =
                             con.prepareStatement(update)) {

                    updatePs.setString(1, newHash);
                    updatePs.setInt(2, user.getId());
                    updatePs.setString(3, oldHash);

                    if (updatePs.executeUpdate() != 1) {
                        throw new IllegalStateException(
                                "Password update failed. Try again.");
                    }
                }
            }
        }
    }

    private static void createAdmin(String password) throws SQLException {

        String sql = "INSERT INTO users "
                + "(username, password_hash, role) "
                + "SELECT ?, ?, 'ADMIN' WHERE NOT EXISTS "
                + "(SELECT 1 FROM users WHERE role = 'ADMIN')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "admin");
            ps.setString(2, PasswordHandler.hashPassword(password));

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println("Administrator created successfully!");
            } else {
                System.out.println("Administrator already exists.");
            }
        }
    }

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            System.out.print("Set initial administrator password: ");
            String password = scanner.nextLine();

            createAdmin(password);

        } catch (Exception e) {
            System.out.println("Administrator setup failed: "
                    + e.getMessage());
        }
    }
}