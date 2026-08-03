package bank.repository;

import bank.entity.Account;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class BankDataStoreTest {
    @TempDir Path tempDir;
    @Test void singletonReturnsSameObject() { assertSame(BankDataStore.getInstance(), BankDataStore.getInstance()); }
    @Test void testingStorePersistsAndReloadsData() {
        BankDataStore store = BankDataStore.createForTesting(tempDir);
        store.accounts().add(new Account("A-0001", "Savings", 500)); store.saveAccounts(); store.reload();
        assertEquals(1, store.accounts().size()); assertEquals(500, store.accounts().get(0).getBalance());
    }
}
