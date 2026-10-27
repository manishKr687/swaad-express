package com.swaadexpress;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Tests that came with the app. */
@SpringBootTest
class AppTests {

    @Autowired
    MenuRepository menu;

    @Autowired
    CouponService coupons;

    @Autowired
    CartService carts;

    @Autowired
    CheckoutService checkout;

    @Test
    void menuHasItems() {
        assertEquals(8, menu.listMenu().size());
    }

    @Test
    void searchFindsBiryani() {
        List<Object> names = menu.search("Biryani").stream().map(r -> r.get("NAME")).toList();
        assertEquals(List.of("Veg Biryani", "Chicken Biryani"), names);
    }

    @Test
    void couponBigOrder() {
        assertEquals(720.0, coupons.applyCoupon(800, "SWAAD10"));
    }

    @Test
    void couponWorks() {
        double result = coupons.applyCoupon(500, "SWAAD10");
        assertTrue(result > 0);
    }

    @Test
    void checkoutHappyPath() {
        carts.addItem(1, 4, 300, 2);
        Map<String, Object> body = checkout.checkout(1, "SWAAD10", "priya@okbank", null, null);
        assertEquals(true, body.get("ok"));
        assertEquals("SWAAD10", body.get("coupon"));
    }
}
