# Swaad Express (Python practice app)

A small food-order app used in **Code Verification Academy**. Swaad Express is a
fictional name. The app was written as if by an AI assistant and **contains
mistakes on purpose**: finding them is the course.

Do not use this code in a real product.

## What it does

Menu → cart → coupon → fake UPI payment → delivery slot → order history, plus
menu search and customer reviews.

Business rules:

- Coupon `SWAAD10` gives 10% off on orders of ₹500 or more
- Delivery fee is ₹40; an empty cart pays no delivery fee
- Tax is 5%
- Each delivery slot takes a limited number of orders

## Run it

You need Python 3.11 or newer (the pinned FastAPI 0.165.0 requires it). Check with `python --version`.

```
python -m venv .venv
source .venv/bin/activate        # Windows: .venv\Scripts\activate
pip install -r requirements.txt
uvicorn app.main:app --reload
```

Open http://127.0.0.1:8000/docs to try every endpoint in the browser.

## Run the tests

```
pytest -q
```

All the tests that came with the app pass. That does not mean the app is correct.

## Folders

| Path | What it holds |
| --- | --- |
| `app/main.py` | The web routes (start here) |
| `app/db.py` | Database tables and sample data |
| `app/menu.py`, `app/cart.py`, `app/coupon.py` | Menu, cart and coupon logic |
| `app/checkout.py` | Turns a cart into a paid order |
| `app/payment.py` | Fake payment gateway |
| `app/delivery.py` | Delivery slots |
| `app/orders.py` | Order history |
| `app/reviews.py` | Customer reviews page |
| `AI_NOTES.md` | Suggestions the AI made, not yet checked |
| `tests/` | Tests that came with the app |

Tested with Python 3.13, FastAPI 0.165.0 and pytest 9.1.1.
