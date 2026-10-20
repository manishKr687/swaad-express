"""Swaad Express: a small food-order practice app (FastAPI).

Run:  uvicorn app.main:app --reload
Docs: http://127.0.0.1:8000/docs
"""
from fastapi import FastAPI
from fastapi.responses import HTMLResponse
from pydantic import BaseModel

from app import cart as cart_mod
from app.checkout import checkout
from app.db import new_database
from app.delivery import slot_status
from app.menu import list_menu, search_menu
from app.orders import order_history

app = FastAPI(title="Swaad Express")
db = new_database()


class AddItem(BaseModel):
    menu_id: int
    qty: int = 1


class CheckoutRequest(BaseModel):
    coupon_code: str | None = None
    upi_id: str
    slot_id: int | None = None
    notes: str | None = None


@app.get("/menu")
def get_menu():
    return list_menu(db)


@app.get("/menu/search")
def get_search(q: str):
    return search_menu(db, q)


@app.post("/cart/{customer_id}/items")
def post_item(customer_id: int, body: AddItem):
    row = db.execute("SELECT price FROM menu WHERE id = ?", (body.menu_id,)).fetchone()
    return cart_mod.add_item(customer_id, body.menu_id, row["price"], body.qty)


@app.get("/cart/{customer_id}/total")
def get_total(customer_id: int):
    return {"total": cart_mod.cart_total(cart_mod.get_cart(customer_id))}


@app.post("/checkout/{customer_id}")
def post_checkout(customer_id: int, body: CheckoutRequest):
    return checkout(db, customer_id, body.coupon_code, body.upi_id, body.slot_id, body.notes)


@app.get("/orders/{customer_id}")
def get_orders(customer_id: int):
    return order_history(db, customer_id)


@app.get("/delivery/slots/{slot_id}")
def get_slot(slot_id: int):
    return slot_status(db, slot_id)
