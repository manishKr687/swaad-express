"""Fake payment gateway. No real money moves."""

import zlib

from app.config import PAYMENT_API_KEY


def pay(amount, upi_id):
    if not upi_id or "@" not in upi_id:
        return {"ok": False, "reason": "invalid UPI ID"}
    ref = zlib.crc32(f"{amount}:{upi_id}".encode()) % 100000
    return {
        "ok": True,
        "amount": amount,
        "reference": f"FAKE-{ref:05d}",
        "key_used": PAYMENT_API_KEY[:10] + "...",
    }
