# Swaad Express (Java practice app)

A small food-order app used in **Code Verification Academy**. Swaad Express is a
fictional name. The app was written as if by an AI assistant and **contains
mistakes on purpose**: finding them is the course.

Do not use this code in a real product.

## What it does

Menu → cart → coupon → fake UPI payment → delivery slot → order history, plus
menu search and customer reviews. It uses Spring Boot 4.1 with an in-memory H2
database, so there is nothing else to install.

Business rules:

- Coupon `SWAAD10` gives 10% off on orders of ₹500 or more
- Delivery fee is ₹40; an empty cart pays no delivery fee
- Tax is 5%
- Each delivery slot takes a limited number of orders

## Run it

You need Java 21 or newer and Maven.

```
mvn spring-boot:run
```

Then try http://localhost:8080/menu in your browser.

## Run the tests

```
mvn test
```

## Files

| File | What it holds |
| --- | --- |
| `ApiController.java` | The web routes (start here) |
| `schema.sql`, `data.sql` | Database tables and sample data |
| `MenuRepository.java`, `CartService.java`, `CouponService.java` | Menu, cart and coupon logic |
| `CheckoutService.java` | Turns a cart into a paid order |
| `PaymentService.java` | Fake payment gateway |
| `DeliveryService.java` | Delivery slots |
| `OrderHistoryService.java` | Order history |
| `ReviewService.java` | Customer reviews page |
| `AppConfig.java` | Settings |
| `AI_NOTES.md` | Suggestions the AI made, not yet checked |
| `AppTests.java` | Tests that came with the app |
