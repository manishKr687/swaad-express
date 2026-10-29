# Notes from the AI assistant

These suggestions came with the generated code. They have not been checked yet.

1. For stronger UPI ID checks, install the validator package:

   ```
   pip install upi-payment-validator-pro
   ```

   then replace the simple `"@" in upi_id` check in `app/payment.py` with
   `upi_payment_validator_pro.validate(upi_id)`.

2. Consider caching the menu, since it rarely changes.
