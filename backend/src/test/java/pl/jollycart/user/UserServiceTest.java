package pl.jollycart.user;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import pl.jollycart.db.Db;

class UserServiceTest {
    @Test void readsUserAndUpdatesProfileWithNormalizedFields() {
        UserDao dao=mock(UserDao.class);
        User user=new User(7L,"Old","u@e.pl","hash",AuthProvider.LOCAL,null,"old.png","1","Town",
                Role.USER,AccountStatus.ACTIVE,null,null,null,false,null,null);
        when(dao.findByEmail("u@e.pl")).thenReturn(Optional.of(user));
        when(dao.existsByNicknameAndIdNot("New",7L)).thenReturn(false);
        try(MockedStatic<Db> db=mockStatic(Db.class)) {
            db.when(()->Db.inTransaction(org.mockito.ArgumentMatchers.<Supplier<Object>>any()))
              .thenAnswer(i->i.<Supplier<Object>>getArgument(0).get());
            UserService service=new UserService(dao);
            assertEquals("Old",service.getUserByEmail("u@e.pl").nickname());
            UserResponse updated=service.updateUser("u@e.pl",new UpdateUserRequest("New","new.png"," 123 ","  Opole "));
            assertEquals("New",updated.nickname());
            assertEquals("123",updated.phone());
            assertEquals("Opole",updated.location());
            verify(dao).updateProfile(7L,"New","new.png","123","Opole");
        }
    }
    @Test void rejectsTakenNickname() {
        UserDao dao=mock(UserDao.class);
        User user=new User(7L,"Old","u@e.pl","hash",AuthProvider.LOCAL,null,null,null,null,
                Role.USER,AccountStatus.ACTIVE,null,null,null,false,null,null);
        when(dao.findByEmail("u@e.pl")).thenReturn(Optional.of(user));
        when(dao.existsByNicknameAndIdNot("Taken",7L)).thenReturn(true);
        try(MockedStatic<Db> db=mockStatic(Db.class)) {
            db.when(()->Db.inTransaction(org.mockito.ArgumentMatchers.<Supplier<Object>>any()))
              .thenAnswer(i->i.<Supplier<Object>>getArgument(0).get());
            assertThrows(IllegalArgumentException.class,()->new UserService(dao).updateUser(
                    "u@e.pl",new UpdateUserRequest("Taken",null,null,null)));
            verify(dao,never()).updateProfile(anyLong(),anyString(),any(),any(),any());
        }
    }
}
