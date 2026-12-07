package com.swaadexpress;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Service;

/** Checkout: turns a cart into a paid order. */
@Service
public class CheckoutService {
    static final double MAX_ORDER_TOTAL = 25000;   // rupees; bigger orders go through the restaurant
    static final double SMALL_ORDER_TOTAL = 99;    // rupees; below this we warn the customer
    static final int MAX_ITEMS = 30;
    static final int LARGE_ORDER_ITEMS = 20;
    static final int MAX_NOTES_LENGTH = 200;
    static final int SMALL_ORDER_ITEMS = 3;
    static final int MEDIUM_ORDER_ITEMS = 10;
    static final int ETA_SMALL_ORDER = 30;         // minutes
    static final int ETA_MEDIUM_ORDER = 40;        // minutes
    static final int ETA_LARGE_ORDER = 55;         // minutes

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
        List<String> warnings = new ArrayList<>();
        CartService.Cart cart = carts.getCart(customerId);

        double subtotal = applyCouponCode(carts.cartTotal(cart), couponCode, result, warnings);
        double tax = round2(subtotal * AppConfig.TAX_RATE);
        double total = round2(subtotal + tax);
        int count = itemCount(cart);

        List<String> errors = checkLimits(total, count, warnings);
        String cleanNotes = cleanNotes(notes, warnings);
        if (!errors.isEmpty()) {
            return failed(result, errors, warnings);
        }

        if (slotId == null) {
            warnings.add("no slot chosen, delivering as soon as possible");
        } else if (!delivery.bookSlot(slotId)) {
            return failed(result, List.of("slot full"), null);
        }

        Map<String, Object> payment = payments.pay(total, upiId);
        if (!(Boolean) payment.get("ok")) {
            return failed(result, List.of(payment.get("reason")), null);
        }

        int orderId = saveOrder(customerId, total, cart);
        result.put("ok", true);
        result.put("orderId", orderId);
        result.put("subtotal", subtotal);
        result.put("tax", tax);
        result.put("total", total);
        result.put("paymentRef", payment.get("reference"));
        result.put("etaMinutes", slotId != null ? null : estimateMinutes(count));
        result.put("notes", cleanNotes);
        result.put("warnings", warnings);
        cart.items.clear();
        return result;
    }

    private double applyCouponCode(double subtotal, String couponCode,
                                   Map<String, Object> result, List<String> warnings) {
        if (couponCode == null) {
            return subtotal;
        }
        String code = couponCode.trim().toUpperCase();
        if (code.isEmpty()) {
            warnings.add("empty coupon code");
            return subtotal;
        }
        double discounted = coupons.applyCoupon(subtotal, code);
        if (discounted < subtotal) {
            result.put("coupon", code);
            result.put("saved", round2(subtotal - discounted));
        } else {
            warnings.add("coupon not applied");
        }
        return discounted;
    }

    private static int itemCount(CartService.Cart cart) {
        return cart.items.stream().mapToInt(CartService.CartItem::qty).sum();
    }

    private static List<String> checkLimits(double total, int count, List<String> warnings) {
        List<String> errors = new ArrayList<>();
        if (total > MAX_ORDER_TOTAL) {
            errors.add("order too large, please call the restaurant");
        }
        if (total > 0 && total < SMALL_ORDER_TOTAL) {
            warnings.add("small order");
        }
        if (count > MAX_ITEMS) {
            errors.add("too many items");
        }
        if (count > LARGE_ORDER_ITEMS) {
            warnings.add("large order, delivery may take longer");
        }
        return errors;
    }

    private static String cleanNotes(String notes, List<String> warnings) {
        if (notes == null) {
            return "";
        }
        if (notes.length() > MAX_NOTES_LENGTH) {
            notes = notes.substring(0, MAX_NOTES_LENGTH);
            warnings.add("notes shortened");
        }
        return notes.replace("\n", " ");
    }

    private static Map<String, Object> failed(Map<String, Object> result, List<?> errors,
                                              List<String> warnings) {
        result.put("ok", false);
        result.put("errors", errors);
        if (warnings != null) {
            result.put("warnings", warnings);
        }
        return result;
    }

    private int saveOrder(int customerId, double total, CartService.Cart cart) {
        GeneratedKeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            var ps = con.prepareStatement(
                    "INSERT INTO orders (customer_id, total, status) VALUES (?, ?, ?)", new String[] {"id"});
            ps.setInt(1, customerId);
            ps.setDouble(2, total);
            ps.setString(3, "PAID");
            return ps;
        }, keys);
        int orderId = keys.getKey().intValue();
        for (CartService.CartItem item : cart.items) {
            jdbc.update("INSERT INTO order_items (order_id, menu_id, qty) VALUES (?, ?, ?)",
                    orderId, item.menuId(), item.qty());
        }
        return orderId;
    }

    private static Integer estimateMinutes(int count) {
        if (count <= SMALL_ORDER_ITEMS) {
            return ETA_SMALL_ORDER;
        }
        if (count <= MEDIUM_ORDER_ITEMS) {
            return ETA_MEDIUM_ORDER;
        }
        return ETA_LARGE_ORDER;
    }

    private static double round2(double value) {
        return Math.round(value * 100) / 100.0;
    }
}
