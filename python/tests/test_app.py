"""Tests that came with the app."""

from fastapi.testclient import TestClient

from app.coupon import apply_coupon
from app.main import app

client = TestClient(app)


def test_menu_has_items():
    response = client.get("/menu")
    assert response.status_code == 200
    assert len(response.json()) == 8


def test_search_finds_biryani():
    names = [
        d["name"] for d in client.get("/menu/search", params={"q": "Biryani"}).json()
    ]
    assert names == ["Veg Biryani", "Chicken Biryani"]


def test_coupon_big_order():
    assert apply_coupon(800, "SWAAD10") == 720


def test_coupon_works():
    result = apply_coupon(500, "SWAAD10")
    assert result


def test_checkout_happy_path():
    client.post("/cart/1/items", json={"menu_id": 4, "qty": 2})
    body = client.post(
        "/checkout/1", json={"upi_id": "priya@okbank", "coupon_code": "SWAAD10"}
    ).json()
    assert body["ok"] is True
    assert body["coupon"] == "SWAAD10"
