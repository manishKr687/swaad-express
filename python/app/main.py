"""Swaad Express: a small food-order practice app (FastAPI).

Run:  uvicorn app.main:app --reload
Docs: http://127.0.0.1:8000/docs
"""
from fastapi import FastAPI
from fastapi.responses import HTMLResponse
from pydantic import BaseModel

from app.db import new_database
from app.menu import list_menu

app = FastAPI(title="Swaad Express")
db = new_database()


@app.get("/menu")
def get_menu():
    return list_menu(db)
