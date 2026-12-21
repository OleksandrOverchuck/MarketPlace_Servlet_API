package pl.jollycart.auth;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class PasswordHasherTest {
    @Test void encodedPasswordMatchesOnlyOriginalValue() {
        PasswordHasher hasher=new PasswordHasher();
        String hash=hasher.encode("CorrectHorseBattery");
        assertTrue(hasher.matches("CorrectHorseBattery",hash));
        assertFalse(hasher.matches("different",hash));
        assertFalse(hasher.matches("anything","not-a-bcrypt-hash"));
    }
}
