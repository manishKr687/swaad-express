"""Checkout: turns a cart into a paid order."""

from app.cart import cart_total, get_cart
from app.config import TAX_RATE
from app.coupon import apply_coupon
from app.delivery import book_slot
from app.payment import pay

MAX_ORDER_TOTAL = 25000  # rupees; bigger orders go through the restaurant
SMALL_ORDER_TOTAL = 99  # rupees; below this we warn the customer
MAX_ITEMS = 30
LARGE_ORDER_ITEMS = 20
MAX_NOTES_LENGTH = 200
SMALL_ORDER_ITEMS = 3
MEDIUM_ORDER_ITEMS = 10
ETA_SMALL_ORDER = 30  # minutes, up to 3 items
ETA_MEDIUM_ORDER = 40  # minutes, up to 10 items
ETA_LARGE_ORDER = 55  # minutes, more than 10 items


def checkout(db, customer_id, coupon_code, upi_id, slot_id, notes=None):
    result: dict[str, object] = {}
    warnings: list[str] = []
    cart = get_cart(customer_id)
    if cart is None:
        return failed(result, ["your cart is empty"])

    subtotal = apply_coupon_code(cart_total(cart), coupon_code, result, warnings)
    tax = round(subtotal * TAX_RATE, 2)
    total = round(subtotal + tax, 2)
    count = item_count(cart)

    errors = check_limits(total, count, warnings)
    notes = clean_notes(notes, warnings)
    if errors:
        return failed(result, errors, warnings)

    if slot_id is None:
        warnings.append("no slot chosen, delivering as soon as possible")
    elif not book_slot(db, slot_id):
        return failed(result, ["slot full"])

    payment = pay(total, upi_id)
    if not payment["ok"]:
        return failed(result, [payment["reason"]])

    order_id = save_order(db, customer_id, total, cart)
    result.update(
        ok=True,
        order_id=order_id,
        subtotal=subtotal,
        tax=tax,
        total=total,
        payment_ref=payment["reference"],
        eta_minutes=None if slot_id is not None else estimate_minutes(count),
        notes=notes,
        warnings=warnings,
    )
    cart["items"] = []
    return result


def apply_coupon_code(subtotal, coupon_code, result, warnings):
    if not coupon_code:
        return subtotal
    code = coupon_code.strip().upper()
    if not code:
        warnings.append("empty coupon code")
        return subtotal
    discounted = apply_coupon(subtotal, code)
    if discounted < subtotal:
        result["coupon"] = code
        result["saved"] = round(subtotal - discounted, 2)
    else:
        warnings.append("coupon not applied")
    return discounted


def item_count(cart):
    return sum(item["qty"] for item in cart["items"])


def check_limits(total, count, warnings):
    errors = []
    if total > MAX_ORDER_TOTAL:
        errors.append("order too large, please call the restaurant")
    if 0 < total < SMALL_ORDER_TOTAL:
        warnings.append("small order")
    if count > MAX_ITEMS:
        errors.append("too many items")
    if count > LARGE_ORDER_ITEMS:
        warnings.append("large order, delivery may take longer")
    return errors


def clean_notes(notes, warnings):
    if notes is None:
        return ""
    if len(notes) > MAX_NOTES_LENGTH:
        notes = notes[:MAX_NOTES_LENGTH]
        warnings.append("notes shortened")
    return notes.replace("\n", " ")


def failed(result, errors, warnings=None):
    result.update(ok=False, errors=errors)
    if warnings is not None:
        result["warnings"] = warnings
    return result


def save_order(db, customer_id, total, cart):
    cur = db.execute(
        "INSERT INTO orders (customer_id, total, status) VALUES (?, ?, ?)",
        (customer_id, total, "PAID"),
    )
    for item in cart["items"]:
        db.execute(
            "INSERT INTO order_items (order_id, menu_id, qty) VALUES (?, ?, ?)",
            (cur.lastrowid, item["menu_id"], item["qty"]),
        )
    db.commit()
    return cur.lastrowid


def estimate_minutes(count):
    if count <= SMALL_ORDER_ITEMS:
        return ETA_SMALL_ORDER
    if count <= MEDIUM_ORDER_ITEMS:
        return ETA_MEDIUM_ORDER
    return ETA_LARGE_ORDER
