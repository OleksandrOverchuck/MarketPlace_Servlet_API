package pl.jollycart.admin;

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
import pl.jollycart.user.Role;
import pl.jollycart.user.User;
import pl.jollycart.user.UserDao;
import pl.jollycart.auth.PasswordHasher;

class AdminInitializerTest {
    private final UserDao users = mock(UserDao.class);
    private final PasswordHasher hasher = mock(PasswordHasher.class);

    private AdminInitializer init(String password) {
        return new AdminInitializer(users, hasher, "admin@x.pl", "admin", password);
    }

    @Test void doesNothingWhenAdminExists() {
        when(users.existsByRole(Role.ADMIN)).thenReturn(true);
        init("").run();
        verify(users, never()).createAdmin(any(), any(), any(), anyBoolean());
    }

    @Test void promotesExistingAccount() {
        User user = mock(User.class);
        when(user.id()).thenReturn(4L);
        when(users.findByEmail("admin@x.pl")).thenReturn(Optional.of(user));
        init("").run();
        verify(users).changeRole(4L, Role.ADMIN);
    }

    @Test void createsAdminWithTemporaryPasswordAndFreeNickname() {
        when(users.existsByNickname("admin")).thenReturn(true);
        when(hasher.encode(AdminInitializer.DEFAULT_PASSWORD)).thenReturn("hash");
        init("").run();
        verify(users).createAdmin("admin_1", "admin@x.pl", "hash", true);
    }

    @Test void rejectsShortConfiguredPassword() {
        assertThrows(IllegalStateException.class, () -> init("short").run());
        verify(users, never()).createAdmin(any(), any(), any(), anyBoolean());
    }
}
