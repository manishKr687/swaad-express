"""Order history."""


def order_history(db, customer_id):
    orders = db.execute(
        "SELECT id, total, status FROM orders WHERE customer_id = ? ORDER BY id",
        (customer_id,),
    ).fetchall()
    result = []
    for order in orders:
        items = db.execute(
            "SELECT menu_id, qty FROM order_items WHERE order_id = ?", (order["id"],)
        ).fetchall()
        names = []
        for item in items:
            row = db.execute(
                "SELECT name FROM menu WHERE id = ?", (item["menu_id"],)
            ).fetchone()
            names.append(f"{row['name']} x{item['qty']}")
        result.append(
            {
                "id": order["id"],
                "total": order["total"],
                "status": order["status"],
                "items": names,
            }
        )
    return result


def orders_by_status(db, customer_id, status):
    rows = db.execute(
        "SELECT id, total, status FROM orders WHERE customer_id = ? AND status = ?",
        (customer_id, status),
    ).fetchall()
    return [dict(r) for r in rows]
