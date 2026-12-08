def bad_direct(db, name):
    # ruleid: sql-built-from-text
    return db.execute(f"SELECT * FROM menu WHERE name = '{name}'")


def bad_two_steps(db, name):
    # ruleid: sql-built-from-text
    query = f"SELECT * FROM menu WHERE name = '{name}'"
    return db.execute(query)


def good_placeholder(db, name):
    # ok: sql-built-from-text
    return db.execute("SELECT * FROM menu WHERE name = ?", (name,))
