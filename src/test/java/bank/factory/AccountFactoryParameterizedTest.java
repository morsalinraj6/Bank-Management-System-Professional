package bank.factory;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class AccountFactoryParameterizedTest {

    @ParameterizedTest(name = "{0} should create {1} account")
    @CsvSource({
            "Savings, Savings",
            "savings, Savings",
            "SAVINGS, Savings",
            "Current, Current",
            "current, Current",
            "CURRENT, Current"
    })
    void supportedAccountTypesAreNormalized(
            String input,
            String expected
    ) {
        String actualAccountType =
                AccountFactory.create(
                        "A-0001",
                        input
                ).getAccountType();

        assertEquals(
                expected,
                actualAccountType
        );
    }

    @ParameterizedTest(name = "{0} account type should be rejected")
    @ValueSource(strings = {
            "Business",
            "Student",
            "Fixed",
            "Unknown"
    })
    void unsupportedAccountTypesAreRejected(String accountType) {
        assertThrows(
                IllegalArgumentException.class,
                () -> AccountFactory.create(
                        "A-0001",
                        accountType
                )
        );
    }
}