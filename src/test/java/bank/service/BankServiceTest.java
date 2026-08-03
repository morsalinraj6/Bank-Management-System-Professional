package bank.service;

import bank.entity.Customer;
import bank.entity.Transaction;
import bank.repository.BankDataStore;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class BankServiceTest {
    @TempDir Path tempDir;

    @BeforeEach void setUp() { BankService.useStore(BankDataStore.createForTesting(tempDir)); }
    @AfterEach void tearDown() { BankService.useDefaultStore(); }

    private Customer register(String suffix) {
        return BankService.register("User " + suffix, suffix + "@mail.com", "user" + suffix,
                "Pass123", "Savings", "Pet?", "cat");
    }

    @Test void registerCreatesCustomerAndAccount() {
        Customer customer = register("one");
        assertEquals("C-0001", customer.getCustomerId()); assertEquals("A-0001", customer.getAccountId());
        assertNotNull(BankService.findAccountById(customer.getAccountId()));
    }
    @Test void registerRejectsDuplicateUsernameAndInvalidEmail() {
        register("one");
        assertThrows(IllegalArgumentException.class, () -> BankService.register("X", "bad", "other", "p", "Savings", "Q", "A"));
        assertThrows(IllegalArgumentException.class, () -> BankService.register("X", "x@mail.com", "userone", "p", "Savings", "Q", "A"));
    }
    @Test void loginSupportsCustomerAndAdmin() {
        Customer customer = register("one");
        assertSame(customer, BankService.login("userone", "Pass123"));
        assertSame(customer, BankService.login("one@mail.com", "Pass123"));
        assertEquals("ADMIN", BankService.login("admin", "admin123"));
        assertNull(BankService.login("userone", "wrong"));
    }
    @Test void depositAndWithdrawUpdateBalanceAndTransactions() {
        Customer customer = register("one");
        Transaction deposit = BankService.deposit(customer, 1000);
        Transaction withdraw = BankService.withdraw(customer, 250);
        assertEquals("DEPOSIT", deposit.getType()); assertEquals("WITHDRAW", withdraw.getType());
        assertEquals(750, customer.getBalance()); assertEquals(2, BankService.customerTransactions(customer.getCustomerId()).size());
    }
    @Test void withdrawRejectsInsufficientBalance() {
        Customer customer = register("one");
        assertThrows(IllegalArgumentException.class, () -> BankService.withdraw(customer, 1));
    }
    @Test void transferMovesMoneyAndCreatesTwoTransactionRecords() {
        Customer sender = register("sender"); Customer receiver = register("receiver");
        BankService.deposit(sender, 1000); BankService.transfer(sender, receiver.getAccountId(), 400);
        assertEquals(600, sender.getBalance()); assertEquals(400, receiver.getBalance());
        assertEquals(3, BankService.transactions().size());
        assertTrue(BankService.transactions().stream().anyMatch(t -> t.getType().equals("TRANSFER_IN")));
    }
    @Test void passwordResetRequiresCorrectAnswer() {
        register("one");
        assertFalse(BankService.resetPassword("userone", "dog", "NewPass"));
        assertTrue(BankService.resetPassword("userone", "CAT", "NewPass"));
        assertNotNull(BankService.login("userone", "NewPass"));
    }
    @Test void profileUpdateChecksDuplicateEmail() {
        Customer first = register("one"); register("two");
        assertThrows(IllegalArgumentException.class, () -> BankService.updateCustomerProfile(first, "First", "two@mail.com", null));
        BankService.updateCustomerProfile(first, "Updated", "updated@mail.com", "NewPass");
        assertEquals("Updated", first.getName()); assertNotNull(BankService.login("updated@mail.com", "NewPass"));
    }
    @Test void totalBalanceAddsAllAccounts() {
        Customer one = register("one"); Customer two = register("two");
        BankService.deposit(one, 100); BankService.deposit(two, 250);
        assertEquals(350, BankService.totalBankBalance());
    }
}
