package pl.jollycart.job;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import pl.jollycart.file.CvFileService;
import pl.jollycart.offer.*;
import pl.jollycart.support.DbTestSupport;
import pl.jollycart.user.*;

class JobApplicationServiceTest {
    private final JobApplicationDao applications = mock(JobApplicationDao.class);
    private final OfferDao offers = mock(OfferDao.class);
    private final CvFileService cvFiles = mock(CvFileService.class);
    private final JobApplicationService service = new JobApplicationService(applications, offers, cvFiles);
    private final User applicant = user(2L);

    private static User user(long id) {
        return new User(id, "user" + id, "u" + id + "@example.com", null, AuthProvider.LOCAL,
                null, null, null, null, Role.USER, AccountStatus.ACTIVE, null, null, null, false, null, null);
    }
    private static Offer offer(OfferType type, long ownerId) {
        return new Offer(4L, "Oferta", "Opis", BigDecimal.TEN, "Warszawa", null, null, null,
                type, OfferStatus.ACTIVE, false, null, ownerId, 1L, null, null);
    }

    @Test void refusesApplicationToSaleOffer() {
        when(offers.findById(4L)).thenReturn(Optional.of(offer(OfferType.SALE, 1L)));
        try (MockedStatic<pl.jollycart.db.Db> ignored = DbTestSupport.mockTransactions()) {
            assertThrows(IllegalArgumentException.class,
                    () -> service.createApplication(4L, applicant, new CreateJobApplicationRequest("Hello")));
        }
        verifyNoInteractions(applications);
    }

    @Test void refusesApplicationToOwnJobOffer() {
        when(offers.findById(4L)).thenReturn(Optional.of(offer(OfferType.JOB, applicant.id())));
        try (MockedStatic<pl.jollycart.db.Db> ignored = DbTestSupport.mockTransactions()) {
            assertThrows(IllegalArgumentException.class,
                    () -> service.createApplication(4L, applicant, new CreateJobApplicationRequest("Hello")));
        }
        verifyNoInteractions(applications);
    }

    @Test void preventsApplyingTwiceToSameOffer() {
        when(offers.findById(4L)).thenReturn(Optional.of(offer(OfferType.JOB, 1L)));
        when(applications.existsByOfferAndUser(4L, applicant.id())).thenReturn(true);
        try (MockedStatic<pl.jollycart.db.Db> ignored = DbTestSupport.mockTransactions()) {
            assertThrows(IllegalArgumentException.class,
                    () -> service.createApplication(4L, applicant, new CreateJobApplicationRequest("Hello")));
        }
        verify(applications, never()).insert(anyLong(), anyLong(), any(), any());
    }

    @Test void onlyOfferOwnerCanSeeApplications() {
        when(offers.findById(4L)).thenReturn(Optional.of(offer(OfferType.JOB, 1L)));
        assertThrows(IllegalArgumentException.class, () -> service.getApplicationsForOffer(4L, applicant));
        verify(applications, never()).findResponsesByOfferId(anyLong());
    }
}
