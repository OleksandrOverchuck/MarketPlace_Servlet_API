package pl.jollycart.admin;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import pl.jollycart.offer.*;
import pl.jollycart.user.*;

class ModerationServiceTest {
    private final UserDao users = mock(UserDao.class);
    private final OfferDao offers = mock(OfferDao.class);
    private final StaffDao staff = mock(StaffDao.class);
    private final ContentCleanupService cleanup = mock(ContentCleanupService.class);
    private final AuditService audit = mock(AuditService.class);
    private final ModerationService service = new ModerationService(users, offers, staff, cleanup, audit);

    @Test void clampsPageAndSizeAndTrimsSearchTerm() {
        when(staff.searchUsers("jan", Role.USER, AccountStatus.ACTIVE, 0, 100)).thenReturn(List.of());
        when(staff.countUsers("jan", Role.USER, AccountStatus.ACTIVE)).thenReturn(0L);
        var result = service.searchUsers("  jan  ", Role.USER, AccountStatus.ACTIVE, -4, 500);
        assertEquals(0, result.page());
        assertEquals(100, result.size());
        verify(staff).searchUsers("jan", Role.USER, AccountStatus.ACTIVE, 0, 100);
    }

    @Test void blankSearchTermIsConvertedToNull() {
        when(staff.searchOffers(null, null, OfferStatus.ACTIVE, 0, 10)).thenReturn(List.of());
        when(staff.countOffers(null, null, OfferStatus.ACTIVE)).thenReturn(0L);
        service.searchOffers("   ", null, OfferStatus.ACTIVE, 0, 10);
        verify(staff).searchOffers(null, null, OfferStatus.ACTIVE, 0, 10);
    }
}
