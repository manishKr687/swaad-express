"""Swaad Express: a small food-order practice app (FastAPI).

Run:  uvicorn app.main:app --reload
Docs: http://127.0.0.1:8000/docs
"""
from fastapi import FastAPI
from fastapi.responses import HTMLResponse
from pydantic import BaseModel

from app import cart as cart_mod
from app.db import new_database
from app.delivery import slot_status
from app.menu import list_menu

app = FastAPI(title="Swaad Express")
db = new_database()


class AddItem(BaseModel):
    menu_id: int
    qty: int = 1


@app.get("/menu")
def get_menu():
    return list_menu(db)


@app.post("/cart/{customer_id}/items")
def post_item(customer_id: int, body: AddItem):
    row = db.execute("SELECT price FROM menu WHERE id = ?", (body.menu_id,)).fetchone()
    return cart_mod.add_item(customer_id, body.menu_id, row["price"], body.qty)


@app.get("/cart/{customer_id}/total")
def get_total(customer_id: int):
    return {"total": cart_mod.cart_total(cart_mod.get_cart(customer_id))}


@app.get("/delivery/slots/{slot_id}")
def get_slot(slot_id: int):
    return slot_status(db, slot_id)
