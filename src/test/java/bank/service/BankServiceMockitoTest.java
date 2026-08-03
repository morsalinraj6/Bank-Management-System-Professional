package bank.service;

import bank.entity.Account;
import bank.entity.Customer;
import bank.entity.Transaction;
import bank.repository.BankDataStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class BankServiceMockitoTest {

    @Mock
    private BankDataStore store;

    private List<Customer> customers;
    private List<Account> accounts;
    private List<Transaction> transactions;

    @BeforeEach
    void setUp() {
        customers = new ArrayList<>();
        accounts = new ArrayList<>();
        transactions = new ArrayList<>();

        when(store.customers())
                .thenReturn(customers);

        when(store.accounts())
                .thenReturn(accounts);

        when(store.transactions())
                .thenReturn(transactions);

        BankService.useStore(store);
    }

    @AfterEach
    void tearDown() {
        BankService.useDefaultStore();
    }

    @Test
    void registrationShouldSaveCustomerAndAccount() {
        Customer customer = BankService.register(
                "Mock User",
                "mock@mail.com",
                "mockuser",
                "Pass123",
                "Savings",
                "What is your pet?",
                "cat"
        );

        assertNotNull(customer);
        assertEquals(1, customers.size());
        assertEquals(1, accounts.size());
        assertSame(customer, customers.get(0));

        verify(store, times(1))
                .saveAccounts();

        verify(store, times(1))
                .saveCustomers();

        verify(store, never())
                .saveTransactions();
    }

    @Test
    void invalidRegistrationShouldNotSaveAnything() {
        assertThrows(
                IllegalArgumentException.class,
                () -> BankService.register(
                        "Mock User",
                        "invalid-email",
                        "mockuser",
                        "Pass123",
                        "Savings",
                        "What is your pet?",
                        "cat"
                )
        );

        verify(store, never())
                .saveCustomers();

        verify(store, never())
                .saveAccounts();

        verify(store, never())
                .saveAll();
    }

    @Test
    void depositShouldSaveAllDataExactlyOnce() {
        Account account = new Account(
                "A-0001",
                "Savings",
                100.0
        );

        Customer customer = createCustomer(
                "C-0001",
                "A-0001",
                100.0
        );

        accounts.add(account);
        customers.add(customer);

        Transaction transaction =
                BankService.deposit(customer, 50.0);

        assertNotNull(transaction);
        assertEquals(
                "DEPOSIT",
                transaction.getType()
        );

        assertEquals(
                150.0,
                customer.getBalance(),
                0.001
        );

        assertEquals(
                150.0,
                account.getBalance(),
                0.001
        );

        assertEquals(
                1,
                transactions.size()
        );

        verify(store, times(1))
                .saveAll();
    }

    @Test
    void failedWithdrawalShouldNotSaveData() {
        Account account = new Account(
                "A-0001",
                "Savings",
                20.0
        );

        Customer customer = createCustomer(
                "C-0001",
                "A-0001",
                20.0
        );

        accounts.add(account);
        customers.add(customer);

        assertThrows(
                IllegalArgumentException.class,
                () -> BankService.withdraw(
                        customer,
                        50.0
                )
        );

        assertTrue(transactions.isEmpty());

        verify(store, never())
                .saveAll();
    }

    @Test
    void profileUpdateShouldSaveCustomerOnly() {
        Customer customer = createCustomer(
                "C-0001",
                "A-0001",
                0.0
        );

        customer.setEmail("old@mail.com");
        customers.add(customer);

        BankService.updateCustomerProfile(
                customer,
                "Updated User",
                "updated@mail.com",
                null
        );

        assertEquals(
                "Updated User",
                customer.getName()
        );

        assertEquals(
                "updated@mail.com",
                customer.getEmail()
        );

        verify(store, times(1))
                .saveCustomers();

        verify(store, never())
                .saveAccounts();

        verify(store, never())
                .saveTransactions();
    }

    private static Customer createCustomer(
            String customerId,
            String accountId,
            double balance
    ) {
        Customer customer = new Customer();

        customer.setCustomerId(customerId);
        customer.setAccountId(accountId);
        customer.setName("Mock User");
        customer.setEmail("mock@mail.com");
        customer.setUsername("mockuser");
        customer.setBalance(balance);

        return customer;
    }
}