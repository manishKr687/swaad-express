"""Menu browsing and search."""


def list_menu(db):
    rows = db.execute("SELECT id, name, category, price FROM menu ORDER BY id").fetchall()
    return [dict(r) for r in rows]
