package bank.strategy;

import bank.entity.Account;
import bank.entity.Customer;
import bank.entity.Transaction;
import bank.repository.BankDataStore;

import java.time.LocalDateTime;

public final class WithdrawStrategy implements TransactionStrategy {
    @Override
    public Transaction execute(BankDataStore store, Customer customer, String ignored, double amount, String transactionId) {
        if (customer == null) throw new IllegalArgumentException("Customer is required");
        if (amount <= 0) throw new IllegalArgumentException("Amount must be greater than zero");
        Account account = store.accounts().stream().filter(a -> a.getAccountId().equalsIgnoreCase(customer.getAccountId()))
                .findFirst().orElseThrow(() -> new IllegalStateException("Account not found"));
        if (account.getBalance() < amount) throw new IllegalArgumentException("Insufficient balance");
        double balance = account.getBalance() - amount;
        account.setBalance(balance);
        customer.setBalance(balance);
        return new Transaction(transactionId, customer.getCustomerId(), account.getAccountId(), null,
                LocalDateTime.now(), "WITHDRAW", amount, balance);
    }
}
