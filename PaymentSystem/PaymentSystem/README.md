# Payment Processing System
### B202 Advanced Programming — Gisma University of Applied Sciences

A console-based Java application demonstrating core Object-Oriented Programming principles through a realistic payment processing system. 
Users can add, process, refund, and audit three types of payments:
Credit Card, PayPal, and Bank Transfer.

---

## Project Structure

```
PaymentSystem/
└── src/
    └── com/paymentapp/
        ├── Main.java                        ← Entry point (demo or interactive)
        ├── model/
        │   ├── Payment.java                 ← Abstract base class
        │   ├── PaymentStatus.java           ← Enum (PENDING, COMPLETED, FAILED, REFUNDED)
        │   ├── CreditCardPayment.java       ← Subclass: credit card
        │   ├── PayPalPayment.java           ← Subclass: PayPal
        │   ├── BankTransferPayment.java     ← Subclass: bank transfer
        │   ├── Refundable.java              ← Interface
        │   └── Loggable.java               ← Interface
        ├── exception/
        │   ├── PaymentException.java        ← Custom checked exception
        │   └── InsufficientFundsException.java
        ├── service/
        │   └── PaymentProcessor.java        ← Core logic (ArrayList, HashMap, polymorphism)
        ├── ui/
        │   └── ConsoleMenu.java             ← Interactive Scanner-based menu
        └── util/
            ├── FileLogger.java              ← File I/O (BufferedWriter)
            └── TransactionIdGenerator.java  ← UUID-based ID generation
```

---

## OOP Concepts Demonstrated

| Concept | Where Applied |
|---|---|
| **Abstraction** | `Payment` abstract class with `processPayment()` and `getPaymentDetails()` |
| **Encapsulation** | All fields private; accessed via getters/setters in every class |
| **Inheritance** | `CreditCardPayment`, `PayPalPayment`, `BankTransferPayment` extend `Payment` |
| **Polymorphism** | `PaymentProcessor` iterates `List<Payment>` and calls `processPayment()` — resolved at runtime |
| **Interfaces** | `Refundable` and `Loggable` — implemented selectively per payment type |
| **Custom Exceptions** | `PaymentException`, `InsufficientFundsException` with extra fields |
| **Collections** | `ArrayList<Payment>` for history; `HashMap<String, Payment>` for ID lookup |
| **File I/O** | `FileLogger` writes audit log to `payment_log.txt` using `BufferedWriter` |
| **Exception Handling** | `try-catch` blocks throughout, `instanceof` + downcast for refund safety |

---

## How to Compile and Run

**Requirements:** JDK 21 

```bash
# 1. Compile — from the PaymentSystem/ directory
find src -name "*.java" | xargs javac -d out/

# 2. Run interactive menu
java -cp out com.paymentapp.Main

# 3. Run scripted demo (no user input — great for the video)
java -cp out com.paymentapp.Main demo
```

---

## Running the Demo

The demo mode (`java -cp out com.paymentapp.Main demo`) walks through all features automatically:

1. Creates one Credit Card, one PayPal, and one Bank Transfer payment
2. Adds an intentionally invalid payment (negative amount) to trigger the custom exception
3. Processes all pending payments — polymorphically
4. Prints a summary table
5. Refunds the PayPal payment via the `Refundable` interface
6. Attempts a refund on the Bank Transfer (gracefully rejected — not `Refundable`)
7. Filters payments by status
8. Prints the full audit log
9. Writes everything to `payment_log.txt`

---

## Key Design Decisions

- **Abstract class over interface for `Payment`**: Payment subclasses share *state* (amount, transactionId, status) and a *concrete* method (`logTransaction`). An abstract class is the right tool here — interfaces cannot hold instance fields.
- **`Refundable` not implemented by `BankTransferPayment`**: Bank transfers in the real world require a reverse transfer, not a direct refund. This models the real domain and shows that interfaces give fine-grained capability control.
- **`HashMap` for ID lookup alongside `ArrayList`**: The list preserves insertion order for display; the map gives O(1) lookup when processing a single payment by ID. 

---

## References

- Liang, Y. D. (2014). *Introduction to Java Programming, Comprehensive Version* (10th ed.). Pearson Education.
- Oracle (2024). *Java SE 21 Documentation*. https://docs.oracle.com/en/java/javase/21/
- Hameed, M. (2026). *B202 Advanced Programming Lecture Slides*. Gisma University of Applied Sciences.
- GeeksForGeeks (2024). *Encapsulation in Java*. https://www.geeksforgeeks.org/encapsulation-in-java/
- Baeldung (2024). *Guide to Java Collections Framework*. https://www.baeldung.com/java-collections
