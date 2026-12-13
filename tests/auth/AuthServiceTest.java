package tests.auth;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import src.auth.AuthService;
import src.storage.CsvStore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthServiceTest {
    @TempDir
    Path dataDirectory;

    @Test
    void accountCanLogInAfterReloadWithoutSavingPlaintextPassword() throws IOException {
        var store = new CsvStore(dataDirectory);
        var auth = new AuthService(store);
        auth.register("Farmer@example.com", "Farmer", "a-test-password");

        assertFalse(Files.readString(dataDirectory.resolve("users.csv")).contains("a-test-password"));
        assertThrows(IllegalArgumentException.class,
                () -> auth.login("farmer@example.com", "wrong-password"));

        var reloaded = new AuthService(store);
        reloaded.login("FARMER@example.com", "a-test-password");
        assertEquals("Farmer", reloaded.currentName());
        reloaded.logout();
        assertNull(reloaded.currentName());
    }
}
