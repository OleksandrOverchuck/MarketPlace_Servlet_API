package pl.jollycart.image;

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
import pl.jollycart.file.FileService;
import pl.jollycart.file.ImageFileValidator;
import pl.jollycart.offer.Offer;
import pl.jollycart.offer.OfferDao;
import pl.jollycart.user.User;

class OfferImageWriteTest {
    private final OfferImageDao images = mock(OfferImageDao.class);
    private final OfferDao offers = mock(OfferDao.class);
    private final FileService files = mock(FileService.class);
    private final OfferImageService service = new OfferImageService(
            images, offers, files, mock(ImageFileValidator.class));
    private final Offer offer = mock(Offer.class);
    private final User user = mock(User.class);

    private void identify() {
        when(user.id()).thenReturn(5L);
        when(user.nickname()).thenReturn("jan");
    }

    private void givenOwnOffer() {
        identify();
        when(offer.id()).thenReturn(1L);
        when(offer.userId()).thenReturn(5L);
        when(offers.findById(1L)).thenReturn(Optional.of(offer));
    }

    @Test void uploadsImageToOwnOffer() {
        givenOwnOffer();
        Part file = mock(Part.class);
        when(files.storeFile(file)).thenReturn("s.png");
        when(images.insert(any())).thenReturn(7L);
        try (MockedStatic<Db> tx = DbTestSupport.mockTransactions()) {
            assertEquals(7L, service.uploadImage(1L, user, file).id());
        }
    }

    @Test void deletesOwnImage() {
        givenOwnOffer();
        when(images.findById(7L)).thenReturn(Optional.of(
                new OfferImage(7L, 1L, "a.png", "s.png", "image/png", 3L, LocalDateTime.now())));
        try (MockedStatic<Db> tx = DbTestSupport.mockTransactions()) {
            service.deleteImage(7L, user);
        }
        verify(files).deleteFile("s.png");
        verify(images).delete(7L);
    }
}
