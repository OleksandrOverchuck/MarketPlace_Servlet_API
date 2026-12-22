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
import pl.jollycart.user.User;

class AuditServiceTest {
    private final AuditLogDao logs = mock(AuditLogDao.class);
    private final AuditService service = new AuditService(logs);

    @Test void truncatesLongDetails() {
        User actor = mock(User.class);
        when(actor.id()).thenReturn(1L);
        when(actor.nickname()).thenReturn("admin");
        service.log(actor, AuditAction.USER_BANNED, "USER", 2L, "x".repeat(1200));
        verify(logs).insert(1L, "admin", AuditAction.USER_BANNED, "USER", 2L, "x".repeat(1000));
    }

    @Test void clampsPaging() {
        service.list(-3, 500);
        verify(logs).findPage(0, 100);
        service.list(2, 0);
        verify(logs).findPage(2, 1);
    }
}
