# Design Pattern Viva Notes

## 1. Singleton — BankDataStore
**Problem:** Multiple screens/services could load separate copies of customers, accounts and transactions.
**Solution:** `getInstance()` returns one shared object for the entire application.
**Benefit:** consistent data, centralized persistence, controlled access.

## 2. Factory Method — AccountFactory
**Problem:** Account creation rules were mixed inside registration logic.
**Solution:** `AccountFactory.create()` validates the requested type and creates a normalized account.
**Benefit:** creation logic is reusable, testable and easy to extend.

## 3. Strategy — TransactionStrategy
**Problem:** Deposit, withdrawal and transfer contain different algorithms and validations.
**Solution:** each operation is implemented by a separate strategy class.
**Benefit:** operations can change independently and new transaction types can be added without making one large method.
