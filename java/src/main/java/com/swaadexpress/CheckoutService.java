package com.swaadexpress;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Service;

/** Checkout: turns a cart into a paid order. */
@Service
public class CheckoutService {
    private final JdbcTemplate jdbc;
    private final CartService carts;
    private final CouponService coupons;
    private final DeliveryService delivery;
    private final PaymentService payments;

    public CheckoutService(JdbcTemplate jdbc, CartService carts, CouponService coupons,
                           DeliveryService delivery, PaymentService payments) {
        this.jdbc = jdbc;
        this.carts = carts;
        this.coupons = coupons;
        this.delivery = delivery;
        this.payments = payments;
    }

    public Map<String, Object> checkout(int customerId, String couponCode, String upiId,
                                        Integer slotId, String notes) {
        Map<String, Object> result = new LinkedHashMap<>();
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        boolean debug = false;
        CartService.Cart cart = carts.getCart(customerId);

        // work out the total
        double subtotal = carts.cartTotal(cart);
        if (couponCode != null) {
            if (!couponCode.trim().isEmpty()) {
                String code = couponCode.trim().toUpperCase();
                double discounted = coupons.applyCoupon(subtotal, code);
                if (discounted < subtotal) {
                    result.put("coupon", code);
                    result.put("saved", Math.round((subtotal - discounted) * 100) / 100.0);
                } else {
                    warnings.add("coupon not applied");
                }
                subtotal = discounted;
            } else {
                warnings.add("empty coupon code");
            }
        }
        double tax = Math.round(subtotal * 0.05 * 100) / 100.0;
        double total = Math.round((subtotal + tax) * 100) / 100.0;

        // limits
        if (total > 25000) {
            errors.add("order too large, please call the restaurant");
        }
        if (total < 99) {
            if (total > 0) {
                warnings.add("small order");
            }
        }
        int count = 0;
        for (CartService.CartItem item : cart.items) {
            count = count + item.qty();
        }
        if (count > 30) {
            errors.add("too many items");
        }
        if (count > 20) {
            warnings.add("large order, delivery may take longer");
        }

        // notes
        if (notes != null) {
            if (notes.length() > 200) {
                notes = notes.substring(0, 200);
                warnings.add("notes shortened");
            }
            notes = notes.replace("\n", " ");
        } else {
            notes = "";
        }

        if (!errors.isEmpty()) {
            result.put("ok", false);
            result.put("errors", errors);
            result.put("warnings", warnings);
            return result;
        }

        // delivery slot
        if (slotId != null) {
            boolean booked = delivery.bookSlot(slotId);
            if (!booked) {
                result.put("ok", false);
                result.put("errors", List.of("slot full"));
                return result;
            }
        } else {
            warnings.add("no slot chosen, delivering as soon as possible");
        }

        // payment
        Map<String, Object> payment = payments.pay(total, upiId);
        if (!(Boolean) payment.get("ok")) {
            result.put("ok", false);
            result.put("errors", List.of(payment.get("reason")));
            return result;
        }

        // save the order
        GeneratedKeyHolder keys = new GeneratedKeyHolder();
        final double orderTotal = total;
        jdbc.update(con -> {
            var ps = con.prepareStatement(
                    "INSERT INTO orders (customer_id, total, status) VALUES (?, ?, ?)", new String[] {"id"});
            ps.setInt(1, customerId);
            ps.setDouble(2, orderTotal);
            ps.setString(3, "PAID");
            return ps;
        }, keys);
        int orderId = keys.getKey().intValue();
        for (CartService.CartItem item : cart.items) {
            jdbc.update("INSERT INTO order_items (order_id, menu_id, qty) VALUES (?, ?, ?)",
                    orderId, item.menuId(), item.qty());
        }

        // estimated time
        Integer eta;
        if (count <= 3) {
            eta = 30;
        } else if (count <= 10) {
            eta = 40;
        } else {
            eta = 55;
        }
        if (slotId != null) {
            eta = null;
        }

        result.put("ok", true);
        result.put("orderId", orderId);
        result.put("subtotal", subtotal);
        result.put("tax", tax);
        result.put("total", total);
        result.put("paymentRef", payment.get("reference"));
        result.put("etaMinutes", eta);
        result.put("notes", notes);
        result.put("warnings", warnings);
        cart.items.clear();
        return result;
    }
}
