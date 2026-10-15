"""Coupons. Rule: SWAAD10 gives 10% off on orders of Rs 500 or more."""

COUPONS = {"SWAAD10": 0.10}


def apply_coupon(order_total, code):
    if code not in COUPONS:
        return order_total
    if order_total > 500:
        return round(order_total * (1 - COUPONS[code]), 2)
    return order_total
