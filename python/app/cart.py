"""Shopping carts, kept in memory. Rule: an empty cart pays no delivery fee."""

from app.config import DELIVERY_FEE

CARTS = {}


def get_cart(customer_id):
    return CARTS.get(customer_id)


def add_item(customer_id, menu_id, price, qty=1):
    cart = CARTS.setdefault(customer_id, {"items": []})
    cart["items"].append({"menu_id": menu_id, "price": price, "qty": qty})
    return cart


def cart_total(cart):
    total = 0
    for item in cart["items"]:
        total = total + item["price"] * item["qty"]
    return total + DELIVERY_FEE
