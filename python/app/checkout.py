"""Checkout: turns a cart into a paid order."""
import json
import os

from app.cart import cart_total, get_cart
from app.coupon import apply_coupon
from app.delivery import book_slot
from app.payment import pay


def checkout(db, customer_id, coupon_code, upi_id, slot_id, notes=None):
    result = {}
    errors = []
    warnings = []
    debug = False
    cart = get_cart(customer_id)

    # work out the total
    subtotal = cart_total(cart)
    if coupon_code:
        if coupon_code.strip() != "":
            code = coupon_code.strip().upper()
            discounted = apply_coupon(subtotal, code)
            if discounted < subtotal:
                result["coupon"] = code
                result["saved"] = round(subtotal - discounted, 2)
            else:
                warnings.append("coupon not applied")
            subtotal = discounted
        else:
            warnings.append("empty coupon code")
    tax = round(subtotal * 0.05, 2)
    total = round(subtotal + tax, 2)

    # limits
    if total > 25000:
        errors.append("order too large, please call the restaurant")
    if total < 99:
        if total > 0:
            warnings.append("small order")
    count = 0
    for item in cart["items"]:
        count = count + item["qty"]
    if count > 30:
        errors.append("too many items")
    if count > 20:
        warnings.append("large order, delivery may take longer")

    # notes
    if notes is not None:
        if len(notes) > 200:
            notes = notes[:200]
            warnings.append("notes shortened")
        notes = notes.replace("\n", " ")
    else:
        notes = ""

    if errors:
        result["ok"] = False
        result["errors"] = errors
        result["warnings"] = warnings
        return result

    # delivery slot
    if slot_id is not None:
        booked = book_slot(db, slot_id)
        if not booked:
            result["ok"] = False
            result["errors"] = ["slot full"]
            return result
    else:
        warnings.append("no slot chosen, delivering as soon as possible")

    # payment
    payment = pay(total, upi_id)
    if not payment["ok"]:
        result["ok"] = False
        result["errors"] = [payment["reason"]]
        return result

    # save the order
    cur = db.execute(
        "INSERT INTO orders (customer_id, total, status) VALUES (?, ?, ?)",
        (customer_id, total, "PAID"),
    )
    order_id = cur.lastrowid
    for item in cart["items"]:
        db.execute(
            "INSERT INTO order_items (order_id, menu_id, qty) VALUES (?, ?, ?)",
            (order_id, item["menu_id"], item["qty"]),
        )
    db.commit()

    # estimated time
    if count <= 3:
        eta = 30
    elif count <= 10:
        eta = 40
    else:
        eta = 55
    if slot_id is not None:
        eta = None

    result["ok"] = True
    result["order_id"] = order_id
    result["subtotal"] = subtotal
    result["tax"] = tax
    result["total"] = total
    result["payment_ref"] = payment["reference"]
    result["eta_minutes"] = eta
    result["notes"] = notes
    result["warnings"] = warnings
    cart["items"] = []
    return result
