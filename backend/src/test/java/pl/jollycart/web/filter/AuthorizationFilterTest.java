package pl.jollycart.web.filter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.Test;

import pl.jollycart.user.*;

class AuthorizationFilterTest {
    private final AuthorizationFilter filter = new AuthorizationFilter();

    private HttpServletRequest request(String method, String path, User user) {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getMethod()).thenReturn(method);
        when(request.getServletPath()).thenReturn(path);
        when(request.getPathInfo()).thenReturn(null);
        when(request.getAttribute(UserStatusFilter.ATTR_USER)).thenReturn(user);
        return request;
    }

    private static User user(Role role) {
        return new User(1L, "u", "u@example.com", null, AuthProvider.LOCAL, null, null, null, null,
                role, AccountStatus.ACTIVE, null, null, null, false, null, null);
    }

    @Test void publicOfferListDoesNotRequireLogin() throws Exception {
        HttpServletRequest request = request("GET", "/api/offers", null);
        HttpServletResponse response = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);
        filter.doFilter(request, response, chain);
        verify(chain).doFilter(request, response);
        verify(response, never()).setStatus(401);
    }

    @Test void privateEndpointRejectsAnonymousRequest() throws Exception {
        HttpServletRequest request = request("GET", "/api/users/me", null);
        HttpServletResponse response = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);
        filter.doFilter(request, response, chain);
        verify(response).setStatus(401);
        verifyNoInteractions(chain);
    }

    @Test void authenticatedUserCanReachOrdinaryProtectedEndpoint() throws Exception {
        HttpServletRequest request = request("GET", "/api/users/me", user(Role.USER));
        HttpServletResponse response = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);
        filter.doFilter(request, response, chain);
        verify(chain).doFilter(request, response);
    }
}
