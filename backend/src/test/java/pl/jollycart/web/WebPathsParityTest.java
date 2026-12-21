package pl.jollycart.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.util.stream.Stream;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Context-path and path-info combinations used by the embedded Servlet API. */
class WebPathsParityTest {
    static Stream<Arguments> pathCases() {
        return Stream.of(
            Arguments.of("/api/auth/login", null, "/api/auth/login"),
            Arguments.of("/api", null, "/api"),
            Arguments.of("", null, ""),
            Arguments.of("/api/auth", "/login", "/api/auth/login"),
            Arguments.of("/api/offers", "/123", "/api/offers/123"),
            Arguments.of("/api/users", "/me", "/api/users/me"),
            Arguments.of("/api", "/users/me", "/api/users/me"),
            Arguments.of("/api", "/offers/12/images", "/api/offers/12/images"),
            Arguments.of("/api/orders", "/11/ship", "/api/orders/11/ship"),
            Arguments.of("/api/moderation", "/disputes/1", "/api/moderation/disputes/1"),
            Arguments.of("/api/payments", "/webhook", "/api/payments/webhook"),
            Arguments.of("/api/categories", "/", "/api/categories/"),
            Arguments.of("/api", "/", "/api/"),
            Arguments.of("/", "/api/auth/login", "//api/auth/login"),
            Arguments.of("/api", "/api/auth/login", "/api/api/auth/login"),
            Arguments.of("/context/api", "/offers", "/context/api/offers"),
            Arguments.of("/api/files", "/name%20x", "/api/files/name%20x"),
            Arguments.of("/api", "/users/ą", "/api/users/ą"),
            Arguments.of("/api", "/users/用户", "/api/users/用户"),
            Arguments.of("/api", "/offers/1?x=1", "/api/offers/1?x=1"),
            Arguments.of("/api", "/offers;jsessionid=abc", "/api/offers;jsessionid=abc")
        );
    }

    @ParameterizedTest(name = "servlet path combination {index}")
    @MethodSource("pathCases")
    void combinesServletPathAndPathInfo(String servletPath, String pathInfo, String expected) {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getServletPath()).thenReturn(servletPath);
        when(request.getPathInfo()).thenReturn(pathInfo);
        assertEquals(expected, WebPaths.of(request));
    }
}
