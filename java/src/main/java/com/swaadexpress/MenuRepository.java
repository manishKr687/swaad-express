package com.swaadexpress;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Menu browsing and search. */
@Repository
public class MenuRepository {
    private final JdbcTemplate jdbc;

    public MenuRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Map<String, Object>> listMenu() {
        return jdbc.queryForList("SELECT id, name, category, price FROM menu ORDER BY id");
    }

    public List<Map<String, Object>> search(String text) {
        String sql = "SELECT id, name, category, price FROM menu WHERE name LIKE '%" + text + "%'";
        return jdbc.queryForList(sql);
    }

    public Integer priceOf(int menuId) {
        return jdbc.queryForObject("SELECT price FROM menu WHERE id = ?", Integer.class, menuId);
    }
}
