package bank.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {
    @Test void generatedSaltIsNotBlankAndUsuallyUnique() {
        String first = PasswordUtil.generateSalt();
        String second = PasswordUtil.generateSalt();
        assertNotNull(first); assertFalse(first.isBlank()); assertNotEquals(first, second);
    }
    @Test void hashCanBeVerified() {
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hash("Secret123", salt);
        assertTrue(PasswordUtil.verify("Secret123", salt, hash));
        assertFalse(PasswordUtil.verify("wrong", salt, hash));
    }
}
