package bank.strategy;

import bank.entity.Customer;
import bank.entity.Transaction;
import bank.repository.BankDataStore;

/** Strategy Pattern contract for banking operations. */
public interface TransactionStrategy {
    Transaction execute(BankDataStore store, Customer customer, String relatedAccountId, double amount, String transactionId);
}
