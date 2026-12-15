package pl.jollycart.web.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class OriginPolicyTest {

    private static final String SELF = "http://localhost:8080";
    private static final List<String> ALLOWED = List.of("http://localhost:5501", "https://app.example.com");

    @Test
    void checksOnlyStateChangingApiRequests() {
        assertTrue(OriginPolicy.isChecked("POST", "/api/offers"));
        assertTrue(OriginPolicy.isChecked("put", "/api/users/me"));
        assertTrue(OriginPolicy.isChecked("DELETE", "/api/offers/1"));
        assertTrue(OriginPolicy.isChecked("PATCH", "/api/notifications/1/read"));

        assertFalse(OriginPolicy.isChecked("GET", "/api/offers"));
        assertFalse(OriginPolicy.isChecked("OPTIONS", "/api/offers"));
        assertFalse(OriginPolicy.isChecked("POST", "/oauth2/authorization/google"));
    }

    @Test
    void stripeWebhookIsNotChecked() {
        assertFalse(OriginPolicy.isChecked("POST", "/api/payments/webhook"));
    }

    @Test
    void allowsConfiguredFrontendAndSameOrigin() {
        assertTrue(OriginPolicy.isAllowed("http://localhost:5501", null, SELF, ALLOWED));
        assertTrue(OriginPolicy.isAllowed("https://app.example.com", null, SELF, ALLOWED));
        assertTrue(OriginPolicy.isAllowed(SELF, null, SELF, ALLOWED));
    }

    @Test
    void rejectsForeignOrigin() {
        assertFalse(OriginPolicy.isAllowed("https://evil.example", null, SELF, ALLOWED));
        assertFalse(OriginPolicy.isAllowed("http://localhost:5502", null, SELF, ALLOWED));
        assertFalse(OriginPolicy.isAllowed("http://app.example.com", null, SELF, ALLOWED));
    }

    @Test
    void rejectsNullOriginAndGarbage() {
        assertFalse(OriginPolicy.isAllowed("null", null, SELF, ALLOWED));
        assertFalse(OriginPolicy.isAllowed("::not a url::", null, SELF, ALLOWED));
    }

    @Test
    void fallsBackToRefererOnlyWithoutOrigin() {
        assertTrue(OriginPolicy.isAllowed(null, "http://localhost:5501/pages/index.html", SELF, ALLOWED));
        assertFalse(OriginPolicy.isAllowed(null, "https://evil.example/x", SELF, ALLOWED));
        // Origin ma pierwszenstwo przed Referer
        assertFalse(OriginPolicy.isAllowed("https://evil.example", "http://localhost:5501/", SELF, ALLOWED));
    }

    @Test
    void allowsNonBrowserClientsWithoutHeaders() {
        assertTrue(OriginPolicy.isAllowed(null, null, SELF, ALLOWED));
        assertTrue(OriginPolicy.isAllowed(" ", " ", SELF, ALLOWED));
    }

    @Test
    void normalizeIgnoresCaseAndDefaultPorts() {
        assertEquals("https://app.example.com", OriginPolicy.normalize("HTTPS://App.Example.com:443/path"));
        assertEquals("http://localhost:5501", OriginPolicy.normalize("http://localhost:5501/"));
        assertNull(OriginPolicy.normalize("localhost:5501"));
        assertNull(OriginPolicy.normalize(null));
    }
}
