package pl.jollycart.web.filter;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Additional method/path and source-origin cases for CSRF policy parity. */
class OriginPolicyParityTest {
    private static final String SELF = "http://localhost:8080";
    private static final List<String> ALLOWED = List.of("http://localhost:5501", "https://app.example.com");

    static Stream<Arguments> checkedCases() {
        return Stream.of(
            Arguments.of("POST", "/api/offers", true),
            Arguments.of("PUT", "/api/users/me", true),
            Arguments.of("DELETE", "/api/offers/1", true),
            Arguments.of("PATCH", "/api/notifications/1/read", true),
            Arguments.of("GET", "/api/offers", false),
            Arguments.of("HEAD", "/api/offers", false),
            Arguments.of("OPTIONS", "/api/offers", false),
            Arguments.of("TRACE", "/api/offers", false),
            Arguments.of("POST", "/oauth2/authorization/google", false),
            Arguments.of("POST", "/api/payments/webhook", false)
        );
    }

    @ParameterizedTest(name = "origin check {0} {1}")
    @MethodSource("checkedCases")
    void determinesWhetherRequestNeedsOriginCheck(String method, String path, boolean expected) {
        assertEquals(expected, OriginPolicy.isChecked(method, path));
    }

    static Stream<Arguments> allowedCases() {
        return Stream.of(
            Arguments.of("http://localhost:5501", null, true),
            Arguments.of("https://app.example.com", null, true),
            Arguments.of(SELF, null, true),
            Arguments.of("https://evil.example", null, false),
            Arguments.of("http://localhost:5502", null, false),
            Arguments.of(null, null, true),
            Arguments.of(" ", " ", true),
            Arguments.of("null", null, false),
            Arguments.of("::not a url::", null, false),
            Arguments.of(null, "http://localhost:5501/pages/index.html", true)
        );
    }

    @ParameterizedTest(name = "origin/referer policy case {index}")
    @MethodSource("allowedCases")
    void evaluatesOriginAndReferer(String origin, String referer, boolean expected) {
        assertEquals(expected, OriginPolicy.isAllowed(origin, referer, SELF, ALLOWED));
    }
}
