package pl.jollycart.web.filter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.util.Optional;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.junit.jupiter.api.Test;

import pl.jollycart.user.*;

class UserStatusFilterTest {
    private final UserDao users = mock(UserDao.class);
    private final UserStatusFilter filter = new UserStatusFilter(users);

    @Test void anonymousRequestContinuesWithoutDatabaseLookup() throws IOException, ServletException {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getSession(false)).thenReturn(null);
        HttpServletResponse response = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        verifyNoInteractions(users);
    }

    @Test void activeSessionLoadsCurrentUserIntoRequest() throws IOException, ServletException {
        HttpSession session = mock(HttpSession.class);
        when(session.getAttribute("jollycart.userEmail")).thenReturn("active@example.com");
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getSession(false)).thenReturn(session);
        when(request.getServletPath()).thenReturn("/api/users/me");
        when(request.getPathInfo()).thenReturn(null);
        User user = new User(4L, "active", "active@example.com", null, AuthProvider.LOCAL,
                null, null, null, null, Role.USER, AccountStatus.ACTIVE, null, null, null, false, null, null);
        when(users.findByEmail("active@example.com")).thenReturn(Optional.of(user));
        HttpServletResponse response = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        verify(request).setAttribute(UserStatusFilter.ATTR_USER, user);
        verify(chain).doFilter(request, response);
    }
}
