package pl.jollycart.validation;

import org.junit.jupiter.api.Test;
import pl.jollycart.auth.dto.RegisterRequest;
import pl.jollycart.web.RequestValidator;
import pl.jollycart.web.RequestValidationException;
import static org.junit.jupiter.api.Assertions.*;

class RegisterRequestValidationTest {
    @Test void rejectsBlankNickname() {
        assertThrows(RequestValidationException.class, () -> RequestValidator.validated(
                new RegisterRequest("", "a@example.com", "password123", "password123")));
    }
    @Test void rejectsMalformedEmail() {
        assertThrows(RequestValidationException.class, () -> RequestValidator.validated(
                new RegisterRequest("ValidName", "bad-email", "password123", "password123")));
    }
}
