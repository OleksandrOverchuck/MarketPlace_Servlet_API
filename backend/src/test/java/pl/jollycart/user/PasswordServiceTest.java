package pl.jollycart.user;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import pl.jollycart.auth.PasswordHasher;
import pl.jollycart.db.Db;

class PasswordServiceTest {
    @Test void changesPasswordAndRejectsInvalidCurrentPassword() {
        UserDao dao=mock(UserDao.class); PasswordHasher hasher=mock(PasswordHasher.class);
        User user=new User(1L,"u","u@e.pl","old",AuthProvider.LOCAL,null,null,null,null,
                Role.USER,AccountStatus.ACTIVE,null,null,null,false,null,null);
        when(dao.findByEmail("u@e.pl")).thenReturn(Optional.of(user));
        when(hasher.matches("old-pass","old")).thenReturn(true);
        when(hasher.encode("new-pass")).thenReturn("new-hash");
        try (MockedStatic<Db> db=mockStatic(Db.class)) {
            db.when(()->Db.inTransaction(org.mockito.ArgumentMatchers.any(Runnable.class)))
              .thenAnswer(i->{ i.<Runnable>getArgument(0).run(); return null; });
            PasswordService service=new PasswordService(dao,hasher);
            service.changePassword("u@e.pl",new ChangePasswordRequest("old-pass","new-pass","new-pass"));
            verify(dao).updatePassword(1L,"new-hash");
            when(hasher.matches("wrong","old")).thenReturn(false);
            assertThrows(IllegalArgumentException.class,()->service.changePassword("u@e.pl",
                    new ChangePasswordRequest("wrong","new-pass","new-pass")));
        }
    }
    @Test void rejectsGoogleAccountsAndMismatchedConfirmation() {
        UserDao dao=mock(UserDao.class); PasswordHasher hasher=mock(PasswordHasher.class);
        User google=new User(1L,"u","u@e.pl",null,AuthProvider.GOOGLE,null,null,null,null,
                Role.USER,AccountStatus.ACTIVE,null,null,null,false,null,null);
        when(dao.findByEmail("u@e.pl")).thenReturn(Optional.of(google));
        try (MockedStatic<Db> db=mockStatic(Db.class)) {
            db.when(()->Db.inTransaction(org.mockito.ArgumentMatchers.any(Runnable.class)))
              .thenAnswer(i->{ i.<Runnable>getArgument(0).run(); return null; });
            PasswordService service=new PasswordService(dao,hasher);
            assertThrows(IllegalArgumentException.class,()->service.changePassword("u@e.pl",
                    new ChangePasswordRequest("a","b","b")));
            verify(dao,never()).updatePassword(anyLong(),anyString());
        }
    }
}
