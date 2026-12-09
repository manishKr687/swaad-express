"""Tests for cancelling an order."""

from app.db import new_database
from app.orders import cancel_order


def make_db():
    db = new_database()
    db.execute(
        "INSERT INTO orders (id, customer_id, total, status) VALUES "
        "(1, 7, 250, 'PAID'), (2, 7, 90, 'DELIVERED')"
    )
    return db


def test_paid_order_can_be_cancelled():
    db = make_db()
    assert cancel_order(db, 7, 1) == {"ok": True, "status": "CANCELLED"}
    status = db.execute("SELECT status FROM orders WHERE id = 1").fetchone()[0]
    assert status == "CANCELLED"


def test_delivered_order_cannot_be_cancelled():
    assert cancel_order(make_db(), 7, 2) == {
        "ok": False,
        "error": "cannot cancel an order that is DELIVERED",
    }


def test_someone_elses_order_is_not_found():
    assert cancel_order(make_db(), 8, 1) == {"ok": False, "error": "order not found"}


def test_missing_order_is_not_found():
    assert cancel_order(make_db(), 7, 99) == {"ok": False, "error": "order not found"}
