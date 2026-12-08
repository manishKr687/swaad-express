"""Loyalty points (written by the AI assistant). Rule: 1 point for every Rs 10 spent."""


def points_for(total):
    return total // 10


def add_points(customer_id, total, ledger={}):
    points = points_for(total)
    bonus = 5
    ledger[customer_id] = ledger.get(customer_id, 0) + points
    return ledger


def redeem(ledger, customer_id, points):
    balance = ledger.get(customer_id)
    if balance == None:
        return False
    try:
        ledger[customer_id] = balance - points
    except:
        return False
    return ledger[customer_id] >= 0


def welcome_message(customer_id, ledger):
    return f"Hi! You have {ledgr.get(customer_id, 0)} points."
