package pl.jollycart.auth;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PasswordHasherAdditionalTest {
 @Test void differentPasswordsDoNotMatchSameHash() { PasswordHasher hasher=new PasswordHasher(); String hash=hasher.encode("correct-password"); assertFalse(hasher.matches("wrong-password", hash)); }
 @Test void encodedPasswordIsNotStoredAsPlainText() { PasswordHasher hasher=new PasswordHasher(); String raw="correct-password"; assertNotEquals(raw, hasher.encode(raw)); }
}
