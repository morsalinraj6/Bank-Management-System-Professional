package bank.factory;

import bank.entity.Account;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AccountFactoryTest {
    @Test void createsSavingsAccountByDefault() {
        Account account = AccountFactory.create("A-0001", null);
        assertEquals("A-0001", account.getAccountId()); assertEquals("Savings", account.getAccountType()); assertEquals(0.0, account.getBalance());
    }
    @Test void normalizesCurrentAccountType() { assertEquals("Current", AccountFactory.create("A-0002", "current").getAccountType()); }
    @Test void rejectsUnsupportedAccountType() { assertThrows(IllegalArgumentException.class, () -> AccountFactory.create("A-1", "Business")); }
}
