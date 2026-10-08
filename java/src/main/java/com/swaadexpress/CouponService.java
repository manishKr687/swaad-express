package com.swaadexpress;

import java.util.Map;

import org.springframework.stereotype.Service;

/** Coupons. Rule: SWAAD10 gives 10% off on orders of Rs 500 or more. */
@Service
public class CouponService {
    private static final Map<String, Double> COUPONS = Map.of("SWAAD10", 0.10);

    public double applyCoupon(double orderTotal, String code) {
        if (!COUPONS.containsKey(code)) {
            return orderTotal;
        }
        if (orderTotal > 500) {
            return Math.round(orderTotal * (1 - COUPONS.get(code)) * 100) / 100.0;
        }
        return orderTotal;
    }
}
