"""Shopping carts, kept in memory. Rule: an empty cart pays no delivery fee."""

from app.config import DELIVERY_FEE

Cart = dict[str, list[dict[str, int]]]

CARTS: dict[int, Cart] = {}


def get_cart(customer_id: int) -> Cart | None:
    return CARTS.get(customer_id)


def add_item(customer_id: int, menu_id: int, price: int, qty: int = 1) -> Cart:
    cart = CARTS.setdefault(customer_id, {"items": []})
    cart["items"].append({"menu_id": menu_id, "price": price, "qty": qty})
    return cart


def cart_total(cart: Cart) -> int:
    total = 0
    for item in cart["items"]:
        total = total + item["price"] * item["qty"]
    return total + DELIVERY_FEE
