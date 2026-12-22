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
import pl.jollycart.db.Db;
import pl.jollycart.support.DbTestSupport;
import pl.jollycart.user.Role;
import pl.jollycart.user.User;
import pl.jollycart.user.UserDao;
import pl.jollycart.web.StatusException;

class AdminServiceEdgeTest {
    private final UserDao users = mock(UserDao.class);
    private final StaffDao staff = mock(StaffDao.class);
    private final ContentCleanupService cleanup = mock(ContentCleanupService.class);
    private final AuditService audit = mock(AuditService.class);
    private final AdminService service = new AdminService(users, staff, cleanup, audit);
    private final User admin = user(1L, Role.ADMIN);

    private User user(long id, Role role) {
        User user = mock(User.class);
        when(user.id()).thenReturn(id);
        when(user.role()).thenReturn(role);
        return user;
    }

    private void refused(Runnable action) {
        try (MockedStatic<Db> tx = DbTestSupport.mockTransactions()) {
            assertThrows(StatusException.class, action::run);
        }
        verifyNoInteractions(cleanup, audit);
    }

    @Test void deletesUserAndWritesAudit() {
        User target = user(2L, Role.USER);
        when(users.findById(2L)).thenReturn(Optional.of(target));
        try (MockedStatic<Db> tx = DbTestSupport.mockTransactions()) {
            service.deleteUser(admin, 2L);
        }
        verify(audit).log(eq(admin), eq(AuditAction.USER_DELETED), eq("USER"), eq(2L), anyString());
        verify(cleanup).deleteUser(target);
    }

    @Test void refusesDeletingSelf() {
        when(users.findById(1L)).thenReturn(Optional.of(admin));
        refused(() -> service.deleteUser(admin, 1L));
    }

    @Test void refusesMissingTarget() {
        refused(() -> service.deleteUser(admin, 2L));
    }

    @Test void refusesChangingAdminRole() {
        User other = user(3L, Role.ADMIN);
        when(users.findById(3L)).thenReturn(Optional.of(other));
        refused(() -> service.changeRole(admin, 3L, Role.USER));
    }

    @Test void unchangedRoleIsNotSavedOrLogged() {
        User target = user(2L, Role.USER);
        when(users.findById(2L)).thenReturn(Optional.of(target));
        when(staff.findUserById(2L)).thenReturn(Optional.of(mock(StaffUserResponse.class)));
        try (MockedStatic<Db> tx = DbTestSupport.mockTransactions()) {
            service.changeRole(admin, 2L, Role.USER);
        }
        verify(users, never()).changeRole(anyLong(), any());
        verifyNoInteractions(audit);
    }
}
