package com.swaadexpress;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

/** Shopping carts, kept in memory. Rule: an empty cart pays no delivery fee. */
@Service
public class CartService {

    public record CartItem(int menuId, int price, int qty) {
    }

    public static class Cart {
        public final List<CartItem> items = new ArrayList<>();
    }

    private final Map<Integer, Cart> carts = new ConcurrentHashMap<>();

    public Cart getCart(int customerId) {
        return carts.get(customerId);
    }

    public Cart addItem(int customerId, int menuId, int price, int qty) {
        Cart cart = carts.computeIfAbsent(customerId, id -> new Cart());
        cart.items.add(new CartItem(menuId, price, qty));
        return cart;
    }

    public int cartTotal(Cart cart) {
        int total = 0;
        for (CartItem item : cart.items) {
            total = total + item.price() * item.qty();
        }
        return total + AppConfig.DELIVERY_FEE;
    }
}
