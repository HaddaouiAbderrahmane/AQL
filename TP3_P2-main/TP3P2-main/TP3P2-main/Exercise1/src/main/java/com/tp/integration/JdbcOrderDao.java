package com.tp.integration;

import java.sql.*;

/**
 * JDBC implementation of OrderDao that persists orders to a real database.
 */
public class JdbcOrderDao implements OrderDao {
    private final String url;
    private final String username;
    private final String password;

    public JdbcOrderDao(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    @Override
    public void saveOrder(Order order) {
        String sql = "INSERT INTO orders (id, product, quantity) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(url, username, password);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, order.getId());
            pstmt.setString(2, order.getProduct());
            pstmt.setInt(3, order.getQuantity());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la sauvegarde de la commande", e);
        }
    }

    public Order findOrderById(long id) {
        String sql = "SELECT id, product, quantity FROM orders WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(url, username, password);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Order(rs.getLong("id"), rs.getString("product"), rs.getInt("quantity"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la lecture de la commande", e);
        }
        return null;
    }

    public void createOrderTable() {
        String sql = "CREATE TABLE IF NOT EXISTS orders (id BIGINT PRIMARY KEY, product VARCHAR(255), quantity INT)";
        try (Connection conn = DriverManager.getConnection(url, username, password);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la création de la table orders", e);
        }
    }
}
