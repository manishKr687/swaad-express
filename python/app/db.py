"""Database setup for Swaad Express (SQLite, standard library only)."""

import sqlite3

MENU = [
    (1, "Masala Dosa", "South Indian", 120),
    (2, "Paneer Butter Masala", "North Indian", 260),
    (3, "Veg Biryani", "Rice", 220),
    (4, "Chicken Biryani", "Rice", 300),
    (5, "Idli Sambar", "South Indian", 80),
    (6, "Chole Bhature", "North Indian", 150),
    (7, "Gulab Jamun", "Dessert", 90),
    (8, "Masala Chai", "Drinks", 40),
]

CUSTOMERS = [(1, "Priya"), (2, "Arjun"), (3, "Meena")]


def connect(path=":memory:"):
    db = sqlite3.connect(path, check_same_thread=False)
    db.row_factory = sqlite3.Row
    return db


def create_schema(db):
    db.executescript(
        """
        CREATE TABLE menu (id INTEGER PRIMARY KEY, name TEXT, category TEXT, price INTEGER);
        CREATE TABLE customers (id INTEGER PRIMARY KEY, name TEXT);
        CREATE TABLE orders (id INTEGER PRIMARY KEY AUTOINCREMENT, customer_id INTEGER,
                             total REAL, status TEXT);
        CREATE TABLE order_items (id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER,
                                  menu_id INTEGER, qty INTEGER);
        CREATE TABLE reviews (id INTEGER PRIMARY KEY AUTOINCREMENT, menu_id INTEGER,
                              author TEXT, text TEXT);
        CREATE TABLE delivery_slots (id INTEGER PRIMARY KEY, label TEXT, remaining INTEGER);
        """
    )
    db.executemany("INSERT INTO menu VALUES (?, ?, ?, ?)", MENU)
    db.executemany("INSERT INTO customers VALUES (?, ?)", CUSTOMERS)
    db.executemany(
        "INSERT INTO delivery_slots VALUES (?, ?, ?)",
        [(1, "7:00-7:30 pm", 5), (2, "7:30-8:00 pm", 1)],
    )
    db.commit()


def new_database(path=":memory:"):
    db = connect(path)
    create_schema(db)
    return db
