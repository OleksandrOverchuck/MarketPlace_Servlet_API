package pl.jollycart.web;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class RouterTest {
    @Test void extractsPathVariablesAndRequiresMatchingHttpMethod() {
        Router router = new Router();
        Handler handler = ctx -> {};
        router.get("/api/offers/{offerId}/images/{imageId}", handler);

        Router.Match match = router.match("GET", "/api/offers/12/images/34");
        assertNotNull(match);
        assertSame(handler, match.handler());
        assertEquals("12", match.pathParams().get("offerId"));
        assertEquals("34", match.pathParams().get("imageId"));
        assertNull(router.match("POST", "/api/offers/12/images/34"));
    }

    @Test void distinguishesUnknownPathFromUnsupportedMethod() {
        Router router = new Router();
        router.get("/api/offers/{id}", ctx -> {});
        assertTrue(router.pathExists("/api/offers/8"));
        assertNull(router.match("DELETE", "/api/offers/8"));
        assertFalse(router.pathExists("/api/users/8"));
    }
}
