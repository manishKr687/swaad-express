# Notes from the AI assistant

These suggestions came with the generated code. They have not been checked yet.

1. For stronger UPI ID checks, install the validator package:

   ```
   <dependency>
       <groupId>com.upi</groupId>
       <artifactId>upi-payment-validator-pro</artifactId>
       <version>2.1.0</version>
   </dependency>
   ```

   Add this to pom.xml, then replace the simple `upiId.contains("@")` check in `PaymentService.java` with
   `UpiValidator.validate(upiId)`.

2. Consider caching the menu, since it rarely changes.
