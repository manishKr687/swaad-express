"""Delivery slots. Each slot can take a limited number of orders."""

import time


def book_slot(db, slot_id):
    row = db.execute(
        "SELECT remaining FROM delivery_slots WHERE id = ?", (slot_id,)
    ).fetchone()
    if row["remaining"] <= 0:
        return False
    time.sleep(0.05)  # confirm the slot with the delivery partner
    db.execute(
        "UPDATE delivery_slots SET remaining = ? WHERE id = ?",
        (row["remaining"] - 1, slot_id),
    )
    db.commit()
    return True


def slot_status(db, slot_id):
    row = db.execute(
        "SELECT label, remaining FROM delivery_slots WHERE id = ?", (slot_id,)
    ).fetchone()
    return dict(row)
