"""Express delivery (written by the AI assistant). Rule: Rs 30 extra, only before 10 pm."""

EXPRESS_FEE = 30


def express_fee(hour: int) -> int:
    if hour < 22:
        return EXPRESS_FEE
    return 0
