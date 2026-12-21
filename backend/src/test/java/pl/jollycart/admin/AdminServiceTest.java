package pl.jollycart.admin;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import pl.jollycart.support.DbTestSupport;
import pl.jollycart.user.*;

class AdminServiceTest {
    private final UserDao users = mock(UserDao.class);
    private final StaffDao staff = mock(StaffDao.class);
    private final ContentCleanupService cleanup = mock(ContentCleanupService.class);
    private final AuditService audit = mock(AuditService.class);
    private final AdminService service = new AdminService(users, staff, cleanup, audit);
    private final User admin = user(1L, Role.ADMIN);

    private static User user(long id, Role role) {
        return new User(id, "u" + id, "u" + id + "@example.com", null, AuthProvider.LOCAL,
                null, null, null, null, role, AccountStatus.ACTIVE, null, null, null, false, null, null);
    }

    @Test void refusesChangingOwnRole() {
        when(users.findById(1L)).thenReturn(Optional.of(admin));
        try (MockedStatic<pl.jollycart.db.Db> ignored = DbTestSupport.mockTransactions()) {
            assertThrows(RuntimeException.class, () -> service.changeRole(admin, 1L, Role.MODERATOR));
        }
        verify(users, never()).changeRole(anyLong(), any());
    }

    @Test void doesNotAllowPromotingUserToAdmin() {
        User target = user(2L, Role.USER);
        when(users.findById(2L)).thenReturn(Optional.of(target));
        try (MockedStatic<pl.jollycart.db.Db> ignored = DbTestSupport.mockTransactions()) {
            assertThrows(RuntimeException.class, () -> service.changeRole(admin, 2L, Role.ADMIN));
        }
        verify(users, never()).changeRole(anyLong(), any());
    }

    @Test void changesRegularUserToModeratorAndAuditsTheChange() {
        User target = user(2L, Role.USER);
        StaffUserResponse response = new StaffUserResponse(2L, "u2", "u2@example.com", Role.MODERATOR,
                AccountStatus.ACTIVE, AuthProvider.LOCAL, null, null, null, null, 0L);
        when(users.findById(2L)).thenReturn(Optional.of(target));
        when(staff.findUserById(2L)).thenReturn(Optional.of(response));
        try (MockedStatic<pl.jollycart.db.Db> ignored = DbTestSupport.mockTransactions()) {
            assertEquals(Role.MODERATOR, service.changeRole(admin, 2L, Role.MODERATOR).role());
        }
        verify(users).changeRole(2L, Role.MODERATOR);
        verify(audit).log(eq(admin), eq(AuditAction.ROLE_CHANGED), eq("USER"), eq(2L), anyString());
    }

    @Test void refusesDeletingAnotherAdministrator() {
        when(users.findById(2L)).thenReturn(Optional.of(user(2L, Role.ADMIN)));
        try (MockedStatic<pl.jollycart.db.Db> ignored = DbTestSupport.mockTransactions()) {
            assertThrows(RuntimeException.class, () -> service.deleteUser(admin, 2L));
        }
        verifyNoInteractions(cleanup, audit);
    }
}
