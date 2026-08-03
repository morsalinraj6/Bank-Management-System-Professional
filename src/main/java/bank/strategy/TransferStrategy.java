package bank.strategy;

import bank.entity.Account;
import bank.entity.Customer;
import bank.entity.Transaction;
import bank.repository.BankDataStore;

import java.time.LocalDateTime;

public final class TransferStrategy implements TransactionStrategy {
    @Override
    public Transaction execute(BankDataStore store, Customer from, String toAccountId, double amount, String transactionId) {
        if (from == null) throw new IllegalArgumentException("Customer is required");
        if (toAccountId == null || toAccountId.isBlank()) throw new IllegalArgumentException("Destination account is required");
        if (amount <= 0) throw new IllegalArgumentException("Amount must be greater than zero");
        Account source = find(store, from.getAccountId(), "Source account not found");
        if (source.getAccountId().equalsIgnoreCase(toAccountId)) throw new IllegalArgumentException("Cannot transfer to your own account");
        Account destination = find(store, toAccountId, "Destination account not found");
        if (source.getBalance() < amount) throw new IllegalArgumentException("Insufficient balance");

        source.setBalance(source.getBalance() - amount);
        destination.setBalance(destination.getBalance() + amount);
        from.setBalance(source.getBalance());
        store.customers().stream().filter(c -> c.getAccountId().equalsIgnoreCase(toAccountId)).findFirst()
                .ifPresent(c -> c.setBalance(destination.getBalance()));

        return new Transaction(transactionId, from.getCustomerId(), source.getAccountId(), destination.getAccountId(),
                LocalDateTime.now(), "TRANSFER_OUT", amount, source.getBalance());
    }

    private static Account find(BankDataStore store, String id, String message) {
        return store.accounts().stream().filter(a -> a.getAccountId().equalsIgnoreCase(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException(message));
    }
}
