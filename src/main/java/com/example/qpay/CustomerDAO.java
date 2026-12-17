package com.example.qpay;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    private void requireAdmin() {
        if (!AuthenticationServer.getCurrentUser().isAdmin()) {
            throw new IllegalArgumentException("Access denied.");
        }
    }

    private void validateCustomer(String name, String email, String phone) {

        if (name == null || name.isBlank() || name.length() > 80) {
            throw new IllegalArgumentException("Enter a valid name.");
        }

        if (email == null || email.length() > 120
                || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Enter a valid email.");
        }

        if (phone == null || !phone.matches("\\+?[0-9]{7,15}")) {
            throw new IllegalArgumentException("Enter a valid phone number.");
        }
    }

    public void addCustomer(String name, String email, String phone,
                            String username, String password)
            throws SQLException {

        requireAdmin();
        validateCustomer(name, email, phone);

        if (username == null
                || !username.matches("[A-Za-z0-9_]{3,40}")) {
            throw new IllegalArgumentException("Enter a valid username.");
        }

        String passwordHash = PasswordHandler.hashPassword(password);

        String customerSQL = "INSERT INTO customers "
                + "(name, email, phone) VALUES (?, ?, ?)";

        String userSQL = "INSERT INTO users "
                + "(username, password_hash, role, customer_id) "
                + "VALUES (?, ?, 'CUSTOMER', ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement customerPS = con.prepareStatement(
                    customerSQL, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement userPS =
                         con.prepareStatement(userSQL)) {

                customerPS.setString(1, name.trim());
                customerPS.setString(2, email.trim());
                customerPS.setString(3, phone.trim());

                customerPS.executeUpdate();

                int customerId;

                try (ResultSet rs = customerPS.getGeneratedKeys()) {

                    if (!rs.next()) {
                        throw new SQLException("Customer creation failed.");
                    }

                    customerId = rs.getInt(1);
                }

                userPS.setString(1, username);
                userPS.setString(2, passwordHash);
                userPS.setInt(3, customerId);

                userPS.executeUpdate();

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }
        }
    }

    public List<Customer> getAllCustomers() throws SQLException {

        requireAdmin();

        List<Customer> customers = new ArrayList<>();

        String sql = "SELECT * FROM customers ORDER BY id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                customers.add(new Customer(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone")
                ));
            }
        }

        return customers;
    }

    public Customer getMyProfile() throws SQLException {

        User user = AuthenticationServer.getCurrentUser();

        if (!user.isCustomer()) {
            throw new IllegalArgumentException("Access denied.");
        }

        String sql = "SELECT * FROM customers WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, user.getCustomerId());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Customer(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("phone")
                    );
                }
            }
        }

        throw new IllegalArgumentException("Customer not found.");
    }

    public void updateCustomer(int id, String name,
                               String email, String phone)
            throws SQLException {

        requireAdmin();
        validateCustomer(name, email, phone);

        String sql = "UPDATE customers "
                + "SET name = ?, email = ?, phone = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name.trim());
            ps.setString(2, email.trim());
            ps.setString(3, phone.trim());
            ps.setInt(4, id);

            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("Customer not found.");
            }
        }
    }
}