package bank.repository;

import bank.data.FileHandler;
import bank.entity.Account;
import bank.entity.Customer;
import bank.entity.Transaction;

import java.nio.file.Path;
import java.util.List;

/** Singleton Pattern: one shared data store for the whole application. */
public final class BankDataStore {
    private static volatile BankDataStore instance;

    private final Path dataDirectory;
    private List<Customer> customers;
    private List<Account> accounts;
    private List<Transaction> transactions;

    private BankDataStore(Path dataDirectory) {
        this.dataDirectory = dataDirectory;
        reload();
    }

    public static BankDataStore getInstance() {
        if (instance == null) {
            synchronized (BankDataStore.class) {
                if (instance == null) instance = new BankDataStore(Path.of("data"));
            }
        }
        return instance;
    }

    public static BankDataStore createForTesting(Path dataDirectory) {
        return new BankDataStore(dataDirectory);
    }

    public synchronized void reload() {
        customers = FileHandler.loadList(path("customers.dat"));
        accounts = FileHandler.loadList(path("accounts.dat"));
        transactions = FileHandler.loadList(path("transactions.dat"));
    }

    public synchronized List<Customer> customers() { return customers; }
    public synchronized List<Account> accounts() { return accounts; }
    public synchronized List<Transaction> transactions() { return transactions; }

    public synchronized void saveCustomers() { FileHandler.saveList(customers, path("customers.dat")); }
    public synchronized void saveAccounts() { FileHandler.saveList(accounts, path("accounts.dat")); }
    public synchronized void saveTransactions() { FileHandler.saveList(transactions, path("transactions.dat")); }
    public synchronized void saveAll() { saveCustomers(); saveAccounts(); saveTransactions(); }

    private String path(String fileName) { return dataDirectory.resolve(fileName).toString(); }
}
