package com.tp.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.MariaDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
public class OrderControllerTest {

    @Container
    private static final MariaDBContainer<?> mariaDB = new MariaDBContainer<>("mariadb:10.6")
            .withDatabaseName("testdb")
            .withUsername("testuser")
            .withPassword("testpass");

    private OrderController orderController;
    private JdbcOrderDao orderDao;

    @BeforeEach
    public void setUp() {
        String url = mariaDB.getJdbcUrl();
        String username = mariaDB.getUsername();
        String password = mariaDB.getPassword();

        orderDao = new JdbcOrderDao(url, username, password);
        orderDao.createOrderTable();

        OrderService orderService = new OrderService(orderDao);
        orderController = new OrderController(orderService);
    }

    @Test
    public void testCreateOrder() {
        // Arrange
        Order order = new Order(1L, "Laptop", 1);

        // Act
        orderController.createOrder(order);

        // Assert - Verify in the real database
        Order savedOrder = orderDao.findOrderById(1L);
        assertNotNull(savedOrder);
        assertEquals(1L, savedOrder.getId());
        assertEquals("Laptop", savedOrder.getProduct());
        assertEquals(1, savedOrder.getQuantity());
    }
}
