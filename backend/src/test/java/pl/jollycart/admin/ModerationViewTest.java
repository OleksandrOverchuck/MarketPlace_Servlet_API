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
import pl.jollycart.offer.OfferDao;
import pl.jollycart.user.UserDao;

class ModerationViewTest {
    private final StaffDao staff = mock(StaffDao.class);
    private final ModerationService service = new ModerationService(mock(UserDao.class), mock(OfferDao.class),
            staff, mock(ContentCleanupService.class), mock(AuditService.class));

    @Test void returnsOfferSearchResults() {
        service.searchOffers(" rower ", 2L, null, -1, 500);
        verify(staff).searchOffers("rower", 2L, null, 0, 100);
        verify(staff).countOffers("rower", 2L, null);
    }

    @Test void returnsStaffViewOfUser() {
        StaffUserResponse response = mock(StaffUserResponse.class);
        when(staff.findUserById(2L)).thenReturn(Optional.of(response));
        assertSame(response, service.getUser(2L));
    }
}
