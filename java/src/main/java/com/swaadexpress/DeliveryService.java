package com.swaadexpress;

import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/** Delivery slots. Each slot can take a limited number of orders. */
@Service
public class DeliveryService {
    private final JdbcTemplate jdbc;

    public DeliveryService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean bookSlot(int slotId) {
        Integer remaining = jdbc.queryForObject(
                "SELECT remaining FROM delivery_slots WHERE id = ?", Integer.class, slotId);
        if (remaining <= 0) {
            return false;
        }
        try {
            Thread.sleep(50); // confirm the slot with the delivery partner
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        jdbc.update("UPDATE delivery_slots SET remaining = ? WHERE id = ?", remaining - 1, slotId);
        return true;
    }

    public Map<String, Object> slotStatus(int slotId) {
        return jdbc.queryForMap("SELECT label, remaining FROM delivery_slots WHERE id = ?", slotId);
    }
}
