# Bank Management System

A Java 17 Swing desktop banking project reorganized into a clean Maven structure with unit tests and three clearly identifiable design patterns.

## Design patterns
1. **Singleton** — `BankDataStore`: one shared, thread-safe data store.
2. **Factory Method** — `AccountFactory`: validates and creates account objects.
3. **Strategy** — `TransactionStrategy` with `DepositStrategy`, `WithdrawStrategy`, and `TransferStrategy`.

## Professional structure
```text
Bank Management System-Professional/
├── pom.xml
├── data/
├── docs/
├── src/main/java/bank/
│   ├── data/          # file persistence
│   ├── entity/        # domain models
│   ├── factory/       # Factory pattern
│   ├── repository/    # Singleton data store
│   ├── service/       # application/business service
│   ├── strategy/      # Strategy pattern
│   └── ui/            # Swing screens
└── src/test/java/bank/
    ├── entity/
    ├── factory/
    ├── repository/
    └── service/
```

## Run
Requirements: JDK 17 and Maven 3.9+

```bash
mvn clean test
mvn package
java -jar target/bank-management-system-2.0.0.jar
```

Demo admin login: `admin` / `admin123`

## Tests included
- registration validation and duplicate checking
- customer/admin login
- password hashing and reset
- deposit, withdraw, transfer
- insufficient balance and invalid input
- profile update and duplicate email
- account factory
- singleton and file persistence
- entity getters/setters/toString

## Notes
- Runtime `.dat` files remain in `data/`.
- Compiled `.class` files are not stored in source folders.
- UI tests are intentionally excluded because Swing UI tests need a separate GUI testing framework; all business logic called by the UI is unit tested.
