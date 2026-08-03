package bank.factory;

import bank.entity.Account;

/** Factory Method Pattern: centralizes account object creation. */
public final class AccountFactory {
    private AccountFactory() {}

    public static Account create(String accountId, String requestedType) {
        String type = requestedType == null || requestedType.isBlank() ? "Savings" : requestedType.trim();
        if (!type.equalsIgnoreCase("Savings") && !type.equalsIgnoreCase("Current")) {
            throw new IllegalArgumentException("Account type must be Savings or Current");
        }
        String normalized = Character.toUpperCase(type.charAt(0)) + type.substring(1).toLowerCase();
        return new Account(accountId, normalized, 0.0);
    }
}
