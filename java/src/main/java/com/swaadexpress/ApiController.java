package com.swaadexpress;

import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** The web routes (start here). */
@RestController
public class ApiController {
  private final MenuRepository menu;
  private final CartService carts;
  private final CheckoutService checkout;
  private final OrderHistoryService orders;
  private final DeliveryService delivery;
  private final ReviewService reviews;

  public ApiController(
      MenuRepository menu,
      CartService carts,
      CheckoutService checkout,
      OrderHistoryService orders,
      DeliveryService delivery,
      ReviewService reviews) {
    this.menu = menu;
    this.carts = carts;
    this.checkout = checkout;
    this.orders = orders;
    this.delivery = delivery;
    this.reviews = reviews;
  }

  public record AddItem(int menuId, Integer qty) {}

  public record CheckoutRequest(String couponCode, String upiId, Integer slotId, String notes) {}

  public record Review(String author, String text) {}

  @GetMapping("/menu")
  public List<Map<String, Object>> getMenu() {
    return menu.listMenu();
  }

  @GetMapping("/menu/search")
  public List<Map<String, Object>> search(@RequestParam("q") String q) {
    return menu.search(q);
  }

  @PostMapping("/cart/{customerId}/items")
  public CartService.Cart addItem(
      @PathVariable("customerId") int customerId, @RequestBody AddItem body) {
    int qty = body.qty() == null ? 1 : body.qty();
    return carts.addItem(customerId, body.menuId(), menu.priceOf(body.menuId()), qty);
  }

  @GetMapping("/cart/{customerId}/total")
  public Map<String, Object> total(@PathVariable("customerId") int customerId) {
    return Map.of("total", carts.getCart(customerId).map(carts::cartTotal).orElse(0));
  }

  @PostMapping("/checkout/{customerId}")
  public Map<String, Object> checkout(
      @PathVariable("customerId") int customerId, @RequestBody CheckoutRequest body) {
    return checkout.checkout(
        customerId, body.couponCode(), body.upiId(), body.slotId(), body.notes());
  }

  @GetMapping("/orders/{customerId}")
  public List<Map<String, Object>> orders(@PathVariable("customerId") int customerId) {
    return orders.history(customerId);
  }

  @GetMapping("/delivery/slots/{slotId}")
  public Map<String, Object> slot(@PathVariable("slotId") int slotId) {
    return delivery.slotStatus(slotId);
  }

  @PostMapping("/orders/{customerId}/{orderId}/cancel")
  public Map<String, Object> cancel(
      @PathVariable("customerId") int customerId, @PathVariable("orderId") int orderId) {
    return orders.cancelOrder(customerId, orderId);
  }

  @PostMapping("/menu/{menuId}/reviews")
  public Map<String, Object> addReview(
      @PathVariable("menuId") int menuId, @RequestBody Review body) {
    reviews.addReview(menuId, body.author(), body.text());
    return Map.of("ok", true);
  }

  @GetMapping(value = "/menu/{menuId}/reviews", produces = MediaType.TEXT_HTML_VALUE)
  public String reviewsPage(@PathVariable("menuId") int menuId) {
    return reviews.reviewsPage(menuId);
  }
}
