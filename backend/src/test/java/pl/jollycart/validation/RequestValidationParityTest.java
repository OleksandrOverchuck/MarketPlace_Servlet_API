package pl.jollycart.validation;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import pl.jollycart.auth.dto.*;
import pl.jollycart.job.CreateJobApplicationRequest;
import pl.jollycart.offer.*;
import pl.jollycart.payment.CheckoutRequest;
import pl.jollycart.rating.RateUserRequest;
import pl.jollycart.user.ChangePasswordRequest;
import pl.jollycart.user.UpdateUserRequest;
import pl.jollycart.web.RequestValidationException;
import pl.jollycart.web.RequestValidator;

/** Boundary and required-field validation matrix for the Servlet API request DTOs. */
class RequestValidationParityTest {
    private static CreateOfferRequest createOffer(String title, String description, BigDecimal price,
            OfferType type, Long categoryId, Integer radius, BigDecimal shipping) {
        return new CreateOfferRequest(title, description, price, "Warszawa", type, categoryId,
                false, null, null, radius, shipping);
    }

    private static UpdateOfferRequest updateOffer(String title, String description, OfferType type,
            OfferStatus status, Long categoryId, Integer radius, BigDecimal shipping) {
        return new UpdateOfferRequest(title, description, null, "Warszawa", type, status, categoryId,
                false, null, null, radius, shipping);
    }

    static Stream<Arguments> validationCases() {
        return Stream.of(
            // RegisterRequest: 8 cases
            Arguments.of(new RegisterRequest("Janek", "jan@example.com", "password123", "password123"), true),
            Arguments.of(new RegisterRequest("", "jan@example.com", "password123", "password123"), false),
            Arguments.of(new RegisterRequest("ab", "jan@example.com", "password123", "password123"), false),
            Arguments.of(new RegisterRequest("x".repeat(31), "jan@example.com", "password123", "password123"), false),
            Arguments.of(new RegisterRequest("Janek", "", "password123", "password123"), false),
            Arguments.of(new RegisterRequest("Janek", "not-an-email", "password123", "password123"), false),
            Arguments.of(new RegisterRequest("Janek", "jan@example.com", "short", "short"), false),
            Arguments.of(new RegisterRequest("Janek", "jan@example.com", "", ""), false),
            // LoginRequest: 5 cases
            Arguments.of(new LoginRequest("jan@example.com", "secret"), true),
            Arguments.of(new LoginRequest("bad-email", "secret"), false),
            Arguments.of(new LoginRequest("", "secret"), false),
            Arguments.of(new LoginRequest("jan@example.com", ""), false),
            Arguments.of(new LoginRequest("jan@example.com", null), false),
            // VerifyEmailRequest: 6 cases
            Arguments.of(new VerifyEmailRequest("jan@example.com", "123456"), true),
            Arguments.of(new VerifyEmailRequest("jan@example.com", "123"), false),
            Arguments.of(new VerifyEmailRequest("jan@example.com", "12ab56"), false),
            Arguments.of(new VerifyEmailRequest("bad", "123456"), false),
            Arguments.of(new VerifyEmailRequest("jan@example.com", ""), false),
            Arguments.of(new VerifyEmailRequest("", "123456"), false),
            // ResendCodeRequest: 3 cases
            Arguments.of(new ResendCodeRequest("jan@example.com"), true),
            Arguments.of(new ResendCodeRequest("bad-email"), false),
            Arguments.of(new ResendCodeRequest(""), false),
            // CreateOfferRequest: 8 cases
            Arguments.of(createOffer("Rower", "Dobry stan", BigDecimal.TEN, OfferType.SALE, 1L, null, null), true),
            Arguments.of(createOffer(" ", "Opis", BigDecimal.TEN, OfferType.SALE, 1L, null, null), false),
            Arguments.of(createOffer("Rower", "", BigDecimal.TEN, OfferType.SALE, 1L, null, null), false),
            Arguments.of(createOffer("Rower", "Opis", BigDecimal.TEN, null, 1L, null, null), false),
            Arguments.of(createOffer("Rower", "Opis", BigDecimal.TEN, OfferType.SALE, null, null, null), false),
            Arguments.of(createOffer("Rower", "Opis", new BigDecimal("-0.01"), OfferType.SALE, 1L, null, null), false),
            Arguments.of(createOffer("Rower", "Opis", BigDecimal.TEN, OfferType.SALE, 1L, -1, null), false),
            Arguments.of(createOffer("Rower", "Opis", BigDecimal.TEN, OfferType.SALE, 1L, null, new BigDecimal("10000.01")), false),
            // UpdateOfferRequest: 4 cases
            Arguments.of(updateOffer("Rower", "Opis", OfferType.SALE, OfferStatus.ACTIVE, 1L, null, null), true),
            Arguments.of(updateOffer("Rower", "Opis", OfferType.SALE, null, 1L, null, null), false),
            Arguments.of(updateOffer("Rower", "Opis", OfferType.SALE, OfferStatus.ACTIVE, 1L, 100001, null), false),
            Arguments.of(updateOffer("Rower", "Opis", OfferType.SALE, OfferStatus.ACTIVE, 1L, null, new BigDecimal("-0.01")), false),
            // Job application: 2 cases
            Arguments.of(new CreateJobApplicationRequest("Jestem zainteresowany"), true),
            Arguments.of(new CreateJobApplicationRequest("x".repeat(5001)), false),
            // UpdateUserRequest: 4 cases
            Arguments.of(new UpdateUserRequest("Janek", null, null, null), true),
            Arguments.of(new UpdateUserRequest("", null, null, null), false),
            Arguments.of(new UpdateUserRequest("ab", null, null, null), false),
            Arguments.of(new UpdateUserRequest("Janek", null, null, "x".repeat(101)), false),
            // ChangePasswordRequest: 3 cases
            Arguments.of(new ChangePasswordRequest("old-password", "new-password", "new-password"), true),
            Arguments.of(new ChangePasswordRequest("", "new-password", "new-password"), false),
            Arguments.of(new ChangePasswordRequest("old-password", "short", "short"), false),
            // Checkout and rating: 2 cases
            Arguments.of(new CheckoutRequest(10L, "Warszawa", "Polna 1", "00-001", "123456789"), true),
            Arguments.of(new RateUserRequest(6), false)
        );
    }

    @ParameterizedTest(name = "request validation case {index}")
    @MethodSource("validationCases")
    void validatesRequestDtos(Object request, boolean valid) {
        if (valid) {
            assertSame(request, RequestValidator.validated(request));
        } else {
            assertThrows(RequestValidationException.class, () -> RequestValidator.validated(request));
        }
    }
}
