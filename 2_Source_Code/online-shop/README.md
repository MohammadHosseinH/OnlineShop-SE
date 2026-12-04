# Online Shop - Phase 1, Part 2

Console (CLI) online shop written in Java 17 with Maven. All data is kept in memory.

## Run

```bash
mvn compile exec:java -Dexec.mainClass=org.example.Main
# or
mvn package && java -jar target/online-shop-1.0-SNAPSHOT.jar
```

In IntelliJ IDEA: open the folder as a Maven project and run `org.example.Main`.

Demo manager account (created by `SampleDataLoader`): `manager@shop.com` / `Manager123`.
Customers register themselves from the guest menu.

## Layers (see the UML document)

| Package | Responsibility |
|---|---|
| `org.example.model` | Entities, Value Objects, enums, domain rules. Depends on no other layer. |
| `org.example.model.exception` | `DomainException` and its subclasses. |
| `org.example.service` | Use cases, in-memory storage (Map / List inside each service), ports (`PasswordEncoder`, `PaymentGateway`). |
| `org.example.service.dto` | Request / view records exchanged between CLI and services. |
| `org.example.cli` | Terminal interaction only: read input, call a service, print the result. |
| `org.example` | `Main` (wiring / manual DI) and `SampleDataLoader`. |

Dependency direction: `Main -> cli -> service -> model`.

## Notes

- Stock is reduced when a payment succeeds; the cart is emptied when the order is placed.
- A failed payment leaves the order payable (`PAYMENT_FAILED`); a paid order cannot be paid twice.
- `SimulatedPaymentGateway.failNextPayment()` forces the next payment to fail (demo / tests).
