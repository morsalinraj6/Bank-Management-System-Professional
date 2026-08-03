package bank.service;

import bank.entity.Customer;
import bank.repository.BankDataStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class BankServiceParameterizedTest {

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        BankService.useStore(
                BankDataStore.createForTesting(tempDir)
        );
    }

    @AfterEach
    void tearDown() {
        BankService.useDefaultStore();
    }

    private Customer registerCustomer() {
        return BankService.register(
                "Parameterized User",
                "parameterized@mail.com",
                "parameterized",
                "Pass123",
                "Savings",
                "What is your pet?",
                "cat"
        );
    }

    @ParameterizedTest(name = "Deposit amount {0} should increase balance")
    @ValueSource(doubles = {
            1.0,
            100.0,
            500.50,
            1000.0
    })
    void validDepositAmountsIncreaseBalance(double amount) {
        Customer customer = registerCustomer();

        BankService.deposit(customer, amount);

        assertEquals(
                amount,
                customer.getBalance(),
                0.001
        );
    }

    @ParameterizedTest(name = "Invalid deposit amount {0} should be rejected")
    @ValueSource(doubles = {
            0.0,
            -1.0,
            -100.50
    })
    void invalidDepositAmountsAreRejected(double amount) {
        Customer customer = registerCustomer();

        assertThrows(
                IllegalArgumentException.class,
                () -> BankService.deposit(customer, amount)
        );
    }

    @ParameterizedTest(name = "Email {0} should be rejected")
    @ValueSource(strings = {
            "invalid",
            "user@",
            "@mail.com",
            "user mail.com",
            "user@mail"
    })
    void invalidEmailsAreRejected(String email) {
        String username = "user" + Math.abs(email.hashCode());

        assertThrows(
                IllegalArgumentException.class,
                () -> BankService.register(
                        "Test User",
                        email,
                        username,
                        "Pass123",
                        "Savings",
                        "What is your pet?",
                        "cat"
                )
        );
    }

    @ParameterizedTest(name = "Login with {0}, expected success: {2}")
    @CsvSource({
            "parameterized, Pass123, true",
            "parameterized@mail.com, Pass123, true",
            "parameterized, wrongPassword, false",
            "unknownUser, Pass123, false"
    })
    void loginSupportsDifferentCredentialCases(
            String login,
            String password,
            boolean expectedSuccess
    ) {
        registerCustomer();

        Object result = BankService.login(login, password);

        assertEquals(
                expectedSuccess,
                result != null
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void nullEmptyAndBlankNamesAreRejected(String name) {
        assertThrows(
                IllegalArgumentException.class,
                () -> BankService.register(
                        name,
                        "blank@mail.com",
                        "blankuser",
                        "Pass123",
                        "Savings",
                        "What is your pet?",
                        "cat"
                )
        );
    }
}