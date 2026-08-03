package bank.service;

import bank.entity.*;
import bank.factory.AccountFactory;
import bank.repository.BankDataStore;
import bank.strategy.*;

import java.time.LocalDateTime;
import java.util.*;

/** Application service/facade used by the Swing UI. */
public final class BankService {
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";
    private static BankDataStore store = BankDataStore.getInstance();

    private BankService() {}
    public static void useStore(BankDataStore customStore) { store = Objects.requireNonNull(customStore); }
    public static void useDefaultStore() { store = BankDataStore.getInstance(); }

    public static List<Customer> customers() { return store.customers(); }
    public static List<Account> accounts() { return store.accounts(); }
    public static List<Transaction> transactions() { return store.transactions(); }

    public static String nextCustomerId() { return nextId("C-", customers().stream().map(Customer::getCustomerId).toList(), 4); }
    public static String nextAccountId() { return nextId("A-", accounts().stream().map(Account::getAccountId).toList(), 4); }
    public static String nextTxnId() { return nextId("T-", transactions().stream().map(Transaction::getTxnId).toList(), 5); }

    public static synchronized Customer register(String name, String email, String username, String password,
            String accountType, String securityQuestion, String securityAnswer) {
        requireText(name, "Name"); requireText(email, "Email"); requireText(username, "Username");
        requireText(password, "Password"); requireText(securityQuestion, "Security question"); requireText(securityAnswer, "Security answer");
        if (!email.matches("^\\S+@\\S+\\.\\S+$")) throw new IllegalArgumentException("Invalid email");
        if (findCustomerByUsername(username) != null) throw new IllegalArgumentException("Username already exists");
        if (findCustomerByEmail(email) != null) throw new IllegalArgumentException("Email already exists");

        Account account = AccountFactory.create(nextAccountId(), accountType);
        String passwordSalt = PasswordUtil.generateSalt();
        String answerSalt = PasswordUtil.generateSalt();
        Customer customer = new Customer(nextCustomerId(), name.trim(), email.trim(), username.trim(),
                PasswordUtil.hash(password, passwordSalt), passwordSalt, securityQuestion.trim(),
                PasswordUtil.hash(securityAnswer.trim().toLowerCase(), answerSalt), answerSalt,
                account.getAccountId(), 0.0);
        accounts().add(account); customers().add(customer); store.saveAccounts(); store.saveCustomers();
        return customer;
    }

    public static Customer findCustomerByUsername(String value) { return findCustomer(value, Customer::getUsername); }
    public static Customer findCustomerByEmail(String value) { return findCustomer(value, Customer::getEmail); }
    public static Customer findCustomerById(String value) { return findCustomer(value, Customer::getCustomerId); }
    public static Customer findCustomerByAccountId(String value) { return findCustomer(value, Customer::getAccountId); }
    public static Account findAccountById(String value) {
        if (value == null) return null;
        return accounts().stream().filter(a -> a.getAccountId().equalsIgnoreCase(value)).findFirst().orElse(null);
    }

    public static Object login(String userOrEmail, String password) {
        if (ADMIN_USERNAME.equalsIgnoreCase(userOrEmail) && ADMIN_PASSWORD.equals(password)) return "ADMIN";
        if (userOrEmail == null || password == null) return null;
        return customers().stream().filter(c -> c.getUsername().equalsIgnoreCase(userOrEmail) || c.getEmail().equalsIgnoreCase(userOrEmail))
                .filter(c -> PasswordUtil.verify(password, c.getPasswordSalt(), c.getPasswordHash())).findFirst().orElse(null);
    }

    public static synchronized void updateCustomerProfile(Customer customer, String name, String email, String newPassword) {
        if (customer == null) throw new IllegalArgumentException("Customer is required");
        requireText(name, "Name");
        if (email == null || !email.matches("^\\S+@\\S+\\.\\S+$")) throw new IllegalArgumentException("Valid email required");
        boolean used = customers().stream().anyMatch(c -> !c.getCustomerId().equals(customer.getCustomerId()) && c.getEmail().equalsIgnoreCase(email));
        if (used) throw new IllegalArgumentException("Email already in use");
        customer.setName(name.trim()); customer.setEmail(email.trim());
        if (newPassword != null && !newPassword.isBlank()) {
            String salt = PasswordUtil.generateSalt(); customer.setPasswordSalt(salt); customer.setPasswordHash(PasswordUtil.hash(newPassword, salt));
        }
        store.saveCustomers();
    }

    public static String getSecurityQuestion(String username) {
        Customer customer = findCustomerByUsername(username); return customer == null ? null : customer.getSecurityQuestion();
    }

    public static synchronized boolean resetPassword(String username, String answer, String newPassword) {
        Customer customer = findCustomerByUsername(username);
        if (customer == null || answer == null) return false;
        if (!PasswordUtil.verify(answer.trim().toLowerCase(), customer.getSecurityAnswerSalt(), customer.getSecurityAnswerHash())) return false;
        requireText(newPassword, "New password");
        String salt = PasswordUtil.generateSalt(); customer.setPasswordSalt(salt); customer.setPasswordHash(PasswordUtil.hash(newPassword, salt));
        store.saveCustomers(); return true;
    }

    public static Transaction deposit(Customer customer, double amount) { return execute(new DepositStrategy(), customer, null, amount); }
    public static Transaction withdraw(Customer customer, double amount) { return execute(new WithdrawStrategy(), customer, null, amount); }
    public static Transaction transfer(Customer customer, String toAccountId, double amount) {
        Transaction out = execute(new TransferStrategy(), customer, toAccountId, amount);
        Customer receiver = findCustomerByAccountId(toAccountId);
        if (receiver != null) {
            Account destination = findAccountById(toAccountId);
            transactions().add(new Transaction(nextTxnId(), receiver.getCustomerId(), toAccountId, customer.getAccountId(),
                    LocalDateTime.now(), "TRANSFER_IN", amount, destination.getBalance()));
            store.saveTransactions();
        }
        return out;
    }

    private static synchronized Transaction execute(TransactionStrategy strategy, Customer customer, String relatedId, double amount) {
        Transaction transaction = strategy.execute(store, customer, relatedId, amount, nextTxnId());
        transactions().add(transaction); store.saveAll(); return transaction;
    }

    public static List<Transaction> customerTransactions(String customerId) {
        return transactions().stream().filter(t -> t.getCustomerId().equalsIgnoreCase(customerId))
                .sorted(Comparator.comparing(Transaction::getDateTime).reversed()).toList();
    }
    public static double totalBankBalance() { return accounts().stream().mapToDouble(Account::getBalance).sum(); }
    public static List<Transaction> allTransactionsSorted() {
        return transactions().stream().sorted(Comparator.comparing(Transaction::getDateTime).reversed()).toList();
    }

    private static Customer findCustomer(String value, java.util.function.Function<Customer, String> field) {
        if (value == null) return null;
        return customers().stream().filter(c -> field.apply(c).equalsIgnoreCase(value)).findFirst().orElse(null);
    }
    private static void requireText(String value, String field) { if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required"); }
    private static String nextId(String prefix, List<String> ids, int width) {
        int max = ids.stream().filter(Objects::nonNull).map(id -> id.replace(prefix, "")).mapToInt(v -> { try { return Integer.parseInt(v); } catch (Exception e) { return 0; } }).max().orElse(0);
        return prefix + String.format("%0" + width + "d", max + 1);
    }
}
