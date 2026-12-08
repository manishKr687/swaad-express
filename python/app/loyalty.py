"""Loyalty points (written by the AI assistant). Rule: 1 point for every Rs 10 spent."""


def points_for(total):
    return total // 10


def add_points(customer_id, total, ledger=None):
    if ledger is None:
        ledger = {}
    points = points_for(total)
    ledger[customer_id] = ledger.get(customer_id, 0) + points
    return ledger


def redeem(ledger, customer_id, points):
    balance = ledger.get(customer_id)
    if balance is None:
        return False
    ledger[customer_id] = balance - points
    return ledger[customer_id] >= 0


def welcome_message(customer_id, ledger):
    return f"Hi! You have {ledger.get(customer_id, 0)} points."
