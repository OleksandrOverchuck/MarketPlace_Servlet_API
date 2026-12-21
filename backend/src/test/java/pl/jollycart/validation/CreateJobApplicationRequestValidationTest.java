package pl.jollycart.validation;

import org.junit.jupiter.api.Test;
import pl.jollycart.job.CreateJobApplicationRequest;
import pl.jollycart.web.RequestValidator;
import pl.jollycart.web.RequestValidationException;
import static org.junit.jupiter.api.Assertions.*;

class CreateJobApplicationRequestValidationTest {
    @Test void acceptsOptionalMessage() {
        var request = new CreateJobApplicationRequest(null);
        assertSame(request, RequestValidator.validated(request));
    }
    @Test void rejectsMessageLongerThanFiveThousandCharacters() {
        var request = new CreateJobApplicationRequest("x".repeat(5001));
        assertThrows(RequestValidationException.class, () -> RequestValidator.validated(request));
    }
}
