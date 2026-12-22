package pl.jollycart.job;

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
import jakarta.servlet.http.Part;
import pl.jollycart.file.CvFileService;
import pl.jollycart.file.StoredFile;
import pl.jollycart.offer.Offer;
import pl.jollycart.offer.OfferDao;
import pl.jollycart.offer.OfferType;
import pl.jollycart.user.User;

class JobApplicationFlowTest {
    private final JobApplicationDao applications = mock(JobApplicationDao.class);
    private final OfferDao offers = mock(OfferDao.class);
    private final CvFileService cv = mock(CvFileService.class);
    private final JobApplicationService service = new JobApplicationService(applications, offers, cv);
    private final Part file = mock(Part.class);
    private final User user = mock(User.class);

    private void identify() {
        when(user.id()).thenReturn(5L);
        when(user.nickname()).thenReturn("jan");
    }

    @Test void createsPendingApplication() {
        identify();
        Offer offer = mock(Offer.class);
        when(offer.type()).thenReturn(OfferType.JOB);
        when(offer.userId()).thenReturn(8L);
        when(offers.findById(1L)).thenReturn(Optional.of(offer));
        try (MockedStatic<Db> tx = DbTestSupport.mockTransactions()) {
            JobApplicationResponse response =
                    service.createApplication(1L, user, new CreateJobApplicationRequest("Hej"));
            assertEquals(JobApplicationStatus.PENDING, response.status());
        }
        verify(applications).insert(eq(1L), eq(5L), eq("Hej"), any());
    }

    @Test void listsOwnApplications() {
        identify();
        List<JobApplicationResponse> expected = List.of(mock(JobApplicationResponse.class));
        when(applications.findResponsesByUserId(5L)).thenReturn(expected);
        assertEquals(expected, service.getMyApplications(user));
    }

    @Test void attachesCvToOwnApplication() {
        identify();
        when(applications.findById(3L)).thenReturn(Optional.of(new JobApplication(3L, 1L, 5L, null)));
        when(cv.storeCv(file)).thenReturn(new StoredFile(40L, "cv.pdf", "x.pdf", "application/pdf", 3L, null));
        try (MockedStatic<Db> tx = DbTestSupport.mockTransactions()) {
            assertEquals(40L, service.uploadCv(3L, user, file).id());
        }
        verify(applications).attachCv(3L, 40L);
    }

    @Test void refusesForeignApplicationAndSecondCv() {
        identify();
        when(applications.findById(3L)).thenReturn(Optional.of(new JobApplication(3L, 1L, 9L, null)));
        when(applications.findById(4L)).thenReturn(Optional.of(new JobApplication(4L, 1L, 5L, 40L)));
        try (MockedStatic<Db> tx = DbTestSupport.mockTransactions()) {
            assertThrows(IllegalArgumentException.class, () -> service.uploadCv(3L, user, file));
            assertThrows(IllegalArgumentException.class, () -> service.uploadCv(4L, user, file));
        }
        verifyNoInteractions(cv);
    }
}
