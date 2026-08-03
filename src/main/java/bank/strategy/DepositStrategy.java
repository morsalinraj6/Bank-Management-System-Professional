package bank.strategy;

import bank.entity.Account;
import bank.entity.Customer;
import bank.entity.Transaction;
import bank.repository.BankDataStore;

import java.time.LocalDateTime;

public final class DepositStrategy implements TransactionStrategy {
    @Override
    public Transaction execute(BankDataStore store, Customer customer, String ignored, double amount, String transactionId) {
        validate(customer, amount);
        Account account = find(store, customer.getAccountId());
        double balance = account.getBalance() + amount;
        account.setBalance(balance);
        customer.setBalance(balance);
        return new Transaction(transactionId, customer.getCustomerId(), account.getAccountId(), null,
                LocalDateTime.now(), "DEPOSIT", amount, balance);
    }

    private static void validate(Customer customer, double amount) {
        if (customer == null) throw new IllegalArgumentException("Customer is required");
        if (amount <= 0) throw new IllegalArgumentException("Amount must be greater than zero");
    }
    private static Account find(BankDataStore store, String id) {
        return store.accounts().stream().filter(a -> a.getAccountId().equalsIgnoreCase(id)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Account not found"));
    }
}
