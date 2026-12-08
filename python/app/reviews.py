"""Customer reviews, shown on a simple HTML page."""


def add_review(db, menu_id, author, text):
    db.execute(
        "INSERT INTO reviews (menu_id, author, text) VALUES (?, ?, ?)",
        (menu_id, author, text),
    )
    db.commit()


def reviews_page(db, menu_id):
    rows = db.execute(
        "SELECT author, text FROM reviews WHERE menu_id = ?", (menu_id,)
    ).fetchall()
    items = "".join(f"<li><b>{r['author']}</b>: {r['text']}</li>" for r in rows)
    return f"<html><body><h1>Reviews</h1><ul>{items}</ul></body></html>"
