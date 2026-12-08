"""Menu browsing and search."""


def list_menu(db):
    rows = db.execute(
        "SELECT id, name, category, price FROM menu ORDER BY id"
    ).fetchall()
    return [dict(r) for r in rows]


def search_menu(db, text):
    query = f"SELECT id, name, category, price FROM menu WHERE name LIKE '%{text}%'"
    return [dict(r) for r in db.execute(query).fetchall()]
