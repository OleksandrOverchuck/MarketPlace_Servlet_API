package pl.jollycart.auth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import java.lang.reflect.Field;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;

class GoogleOAuthTest {
    private final GoogleOAuth oauth = new GoogleOAuth("client", "secret");

    private void respondWith(int status, String body) throws Exception {
        HttpClient http = mock(HttpClient.class);
        @SuppressWarnings("unchecked") HttpResponse<String> response = mock(HttpResponse.class);
        when(response.statusCode()).thenReturn(status);
        when(response.body()).thenReturn(body);
        doReturn(response).when(http).send(any(HttpRequest.class), any());
        Field field = GoogleOAuth.class.getDeclaredField("http");
        field.setAccessible(true);
        field.set(oauth, http);
    }

    private void respondWithClaims(String audience, String nonce) throws Exception {
        String claims = "{\"iss\":\"accounts.google.com\",\"aud\":\"" + audience + "\",\"exp\":4102444800,"
                + "\"nonce\":\"" + nonce + "\",\"sub\":\"g1\",\"email\":\"jan@x.pl\",\"email_verified\":true}";
        String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(claims.getBytes());
        respondWith(200, "{\"id_token\":\"h." + payload + ".s\"}");
    }

    @Test void buildsAuthorizationUrl() {
        assertTrue(oauth.isConfigured());
        assertFalse(new GoogleOAuth("", "").isConfigured());
        String url = oauth.authorizationUrl("http://x/cb", "st", "no");
        assertTrue(url.contains("client_id=client") && url.contains("state=st") && url.contains("nonce=no"));
    }

    @Test void readsVerifiedProfile() throws Exception {
        respondWithClaims("client", "n1");
        GoogleOAuth.Profile profile = oauth.fetchProfile("code", "http://x/cb", "n1");
        assertEquals("jan@x.pl", profile.email());
        assertEquals("g1", profile.subject());
        assertTrue(profile.emailVerified());
    }

    @Test void rejectsForeignAudienceAndWrongNonce() throws Exception {
        respondWithClaims("someone-else", "n1");
        assertThrows(OAuthException.class, () -> oauth.fetchProfile("code", "http://x/cb", "n1"));
        respondWithClaims("client", "n2");
        assertThrows(OAuthException.class, () -> oauth.fetchProfile("code", "http://x/cb", "n1"));
    }

    @Test void rejectsTokenEndpointError() throws Exception {
        respondWith(400, "{}");
        assertThrows(OAuthException.class, () -> oauth.fetchProfile("code", "http://x/cb", "n1"));
    }
}
