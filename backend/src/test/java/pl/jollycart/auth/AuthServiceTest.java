package pl.jollycart.auth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import pl.jollycart.user.*;

class AuthServiceTest {
    private final UserDao users = mock(UserDao.class);
    private final PasswordHasher hasher = mock(PasswordHasher.class);
    private final AuthService service = new AuthService(users, hasher);

    private User user(AccountStatus status, AuthProvider provider, String hash) {
        return new User(1L,"tester","a@b.pl",hash,provider,null,null,null,null,
                Role.USER,status,null,null,null,false,null,null);
    }

    @Test void authenticatesLocalUser() {
        User user=user(AccountStatus.ACTIVE,AuthProvider.LOCAL,"hash");
        when(users.findByEmail("a@b.pl")).thenReturn(Optional.of(user));
        when(hasher.matches("secret","hash")).thenReturn(true);
        assertSame(user,service.authenticate("a@b.pl","secret"));
    }
    @Test void rejectsWrongPasswordAndUnknownUser() {
        when(users.findByEmail("a@b.pl")).thenReturn(Optional.empty());
        assertThrows(AuthenticationFailedException.class,()->service.authenticate("a@b.pl","bad"));
        when(users.findByEmail("a@b.pl")).thenReturn(Optional.of(user(AccountStatus.ACTIVE,AuthProvider.LOCAL,"hash")));
        when(hasher.matches("bad","hash")).thenReturn(false);
        assertThrows(AuthenticationFailedException.class,()->service.authenticate("a@b.pl","bad"));
    }
    @Test void rejectsBannedAccount() {
        when(users.findByEmail("a@b.pl")).thenReturn(Optional.of(user(AccountStatus.BANNED,AuthProvider.LOCAL,"hash")));
        when(hasher.matches("secret","hash")).thenReturn(true);
        assertThrows(AccountBannedException.class,()->service.authenticate("a@b.pl","secret"));
        verify(hasher).matches("secret","hash");
    }
}
