package pl.jollycart.web;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import pl.jollycart.auth.*;
import pl.jollycart.offer.*;

class ApiRoutesTest {
    @Test void authHandlersRegisterPublicAndSessionRoutes() {
        Router router = new Router();
        new AuthHandlers(mock(AuthService.class), mock(RegistrationService.class)).routes(router);

        assertTrue(router.pathExists("/api/auth/register"));
        assertTrue(router.pathExists("/api/auth/verify-email"));
        assertTrue(router.pathExists("/api/auth/resend-code"));
        assertTrue(router.pathExists("/api/auth/login"));
        assertTrue(router.pathExists("/api/auth/me"));
        assertTrue(router.pathExists("/api/auth/logout"));
    }

    @Test void offerHandlersRegisterCollectionAndItemRoutes() {
        Router router = new Router();
        new OfferHandlers(mock(OfferService.class)).routes(router);

        assertNotNull(router.match("POST", "/api/offers"));
        assertNotNull(router.match("GET", "/api/offers"));
        assertNotNull(router.match("GET", "/api/offers/me"));
        assertNotNull(router.match("GET", "/api/offers/count"));
        assertNotNull(router.match("GET", "/api/offers/123"));
        assertNotNull(router.match("PUT", "/api/offers/123"));
        assertNotNull(router.match("DELETE", "/api/offers/123"));
    }
}
