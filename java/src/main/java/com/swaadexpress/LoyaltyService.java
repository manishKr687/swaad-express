package com.swaadexpress;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

/** Loyalty points (written by the AI assistant). Rule: 1 point for every Rs 10 spent. */
@Service
public class LoyaltyService {

    private final Map<Integer, Integer> ledger = new HashMap<>();

    public int pointsFor(int total) {
        return total / 10;
    }

    public void addPoints(int customerId, int total) {
        int points = pointsFor(total);
        int bonus = 5;
        ledger.merge(customerId, points, Integer::sum);
    }

    public boolean redeem(int customerId, int points) {
        Integer balance = ledger.get(customerId);
        if (balance == null) {
            return false;
        }
        try {
            ledger.put(customerId, balance - points);
        } catch (Exception e) {
        }
        return ledger.get(customerId) >= 0;
    }

    public boolean isGoldMember(String tier) {
        return tier == "GOLD";
    }
}
