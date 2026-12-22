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
import pl.jollycart.db.Db;
import pl.jollycart.support.DbTestSupport;
import pl.jollycart.user.AuthProvider;
import pl.jollycart.user.User;
import pl.jollycart.user.UserDao;

class GoogleAccountTest {
    private final UserDao users = mock(UserDao.class);
    private final AuthService service = new AuthService(users, mock(PasswordHasher.class));
    private final User user = mock(User.class);

    private User login(String name) {
        try (MockedStatic<Db> tx = DbTestSupport.mockTransactions()) {
            return service.getOrCreateGoogleUser("jan@x.pl", "g1", name, "pic");
        }
    }

    @Test void returnsAlreadyLinkedAccount() {
        when(users.findByAuthProviderAndProviderId(AuthProvider.GOOGLE, "g1")).thenReturn(Optional.of(user));
        assertSame(user, login("Jan"));
        verify(users, never()).createGoogle(any(), any(), any(), any());
    }

    @Test void linksAccountWithSameEmail() {
        when(user.id()).thenReturn(3L);
        when(users.findByEmail("jan@x.pl")).thenReturn(Optional.of(user));
        when(users.findById(3L)).thenReturn(Optional.of(user));
        assertSame(user, login("Jan"));
        verify(users).linkGoogle(3L, "g1", "pic");
    }

    @Test void refusesEmailLinkedToAnotherGoogleAccount() {
        when(user.providerId()).thenReturn("other");
        when(users.findByEmail("jan@x.pl")).thenReturn(Optional.of(user));
        assertThrows(IllegalArgumentException.class, () -> login("Jan"));
    }

    @Test void createsAccountWithUniqueNickname() {
        when(users.existsByNickname("Jan_Kowalski")).thenReturn(true);
        when(users.createGoogle("Jan_Kowalski_1", "jan@x.pl", "g1", "pic")).thenReturn(9L);
        when(users.findById(9L)).thenReturn(Optional.of(user));
        assertSame(user, login("Jan Kowalski"));
    }
}
