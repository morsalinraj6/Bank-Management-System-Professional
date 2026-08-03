package bank.entity;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class EntityTest {
    @Test void accountGettersSettersAndToStringWork() {
        Account account = new Account("A-1", "Savings", 10); account.setBalance(25);
        assertEquals(25, account.getBalance()); assertTrue(account.toString().contains("A-1"));
    }
    @Test void customerGettersSettersAndToStringWork() {
        Customer customer = new Customer(); customer.setCustomerId("C-1"); customer.setName("A"); customer.setUsername("u");
        assertEquals("C-1", customer.getCustomerId()); assertTrue(customer.toString().contains("u"));
    }
    @Test void transactionGettersSettersAndToStringWork() {
        Transaction transaction = new Transaction("T-1", "C-1", "A-1", null, LocalDateTime.now(), "DEPOSIT", 50, 50);
        assertEquals("DEPOSIT", transaction.getType()); assertTrue(transaction.toString().contains("T-1"));
    }
}
