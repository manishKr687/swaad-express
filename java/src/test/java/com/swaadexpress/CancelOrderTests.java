package com.swaadexpress;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** Tests for cancelling an order. */
@SpringBootTest
class CancelOrderTests {

  @Autowired OrderHistoryService orders;

  @Autowired JdbcTemplate jdbc;

  @BeforeEach
  void addOrders() {
    jdbc.update("DELETE FROM orders WHERE id IN (901, 902)");
    jdbc.update(
        "INSERT INTO orders (id, customer_id, total, status) VALUES "
            + "(901, 7, 250, 'PAID'), (902, 7, 90, 'DELIVERED')");
  }

  @Test
  void paidOrderCanBeCancelled() {
    assertEquals(Map.of("ok", true, "status", "CANCELLED"), orders.cancelOrder(7, 901));
    assertEquals(
        "CANCELLED", jdbc.queryForObject("SELECT status FROM orders WHERE id = 901", String.class));
  }

  @Test
  void deliveredOrderCannotBeCancelled() {
    assertEquals(
        Map.of("ok", false, "error", "cannot cancel an order that is DELIVERED"),
        orders.cancelOrder(7, 902));
  }

  @Test
  void someoneElsesOrderIsNotFound() {
    assertEquals(Map.of("ok", false, "error", "order not found"), orders.cancelOrder(8, 901));
  }

  @Test
  void missingOrderIsNotFound() {
    assertEquals(Map.of("ok", false, "error", "order not found"), orders.cancelOrder(7, 999));
  }
}
