package pl.jollycart.web;

import org.junit.jupiter.api.Test;
import pl.jollycart.auth.dto.RegisterRequest;
import static org.junit.jupiter.api.Assertions.*;

class RequestValidatorTest {
    @Test void returnsValidDtoUnchanged() {
        RegisterRequest request = new RegisterRequest("Janek", "jan@example.com", "password123", "password123");
        assertSame(request, RequestValidator.validated(request));
    }
    @Test void rejectsInvalidEmailAndShortNickname() {
        RegisterRequest request = new RegisterRequest("x", "not-an-email", "password123", "password123");
        assertThrows(RequestValidationException.class, () -> RequestValidator.validated(request));
    }
}
