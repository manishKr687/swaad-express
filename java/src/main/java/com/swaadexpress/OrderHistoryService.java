package com.swaadexpress;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/** Order history. */
@Service
public class OrderHistoryService {
  private final JdbcTemplate jdbc;

  public OrderHistoryService(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  public List<Map<String, Object>> history(int customerId) {
    List<Map<String, Object>> orders =
        jdbc.queryForList(
            "SELECT id, total, status FROM orders WHERE customer_id = ? ORDER BY id", customerId);
    List<Map<String, Object>> result = new ArrayList<>();
    for (Map<String, Object> order : orders) {
      List<Map<String, Object>> items =
          jdbc.queryForList(
              "SELECT menu_id, qty FROM order_items WHERE order_id = ?", order.get("ID"));
      List<String> names = new ArrayList<>();
      for (Map<String, Object> item : items) {
        String name =
            jdbc.queryForObject(
                "SELECT name FROM menu WHERE id = ?", String.class, item.get("MENU_ID"));
        names.add(name + " x" + item.get("QTY"));
      }
      Map<String, Object> row = new LinkedHashMap<>();
      row.put("id", order.get("ID"));
      row.put("total", order.get("TOTAL"));
      row.put("status", order.get("STATUS"));
      row.put("items", names);
      result.add(row);
    }
    return result;
  }

  public List<Map<String, Object>> ordersByStatus(int customerId, String status) {
    return jdbc.queryForList(
        "SELECT id, total, status FROM orders WHERE customer_id = ? AND status = ?",
        customerId,
        status);
  }

  /** Cancel a paid order that has not left the kitchen yet. */
  public Map<String, Object> cancelOrder(int customerId, int orderId) {
    List<Map<String, Object>> rows =
        jdbc.queryForList("SELECT id, customer_id, status FROM orders WHERE id = ?", orderId);
    if (rows.isEmpty() || ((Number) rows.get(0).get("CUSTOMER_ID")).intValue() != customerId) {
      return Map.of("ok", false, "error", "order not found");
    }
    String status = (String) rows.get(0).get("STATUS");
    if (!"PAID".equals(status)) {
      return Map.of("ok", false, "error", "cannot cancel an order that is " + status);
    }
    jdbc.update("UPDATE orders SET status = 'CANCELLED' WHERE id = ?", orderId);
    return Map.of("ok", true, "status", "CANCELLED");
  }
}
