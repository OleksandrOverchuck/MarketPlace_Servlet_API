package pl.jollycart.image;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import pl.jollycart.file.*;
import pl.jollycart.offer.*;
import pl.jollycart.support.DbTestSupport;
import pl.jollycart.user.*;

class OfferImageServiceTest {
    private final OfferImageDao images = mock(OfferImageDao.class);
    private final OfferDao offers = mock(OfferDao.class);
    private final FileService files = mock(FileService.class);
    private final ImageFileValidator validator = mock(ImageFileValidator.class);
    private final OfferImageService service = new OfferImageService(images, offers, files, validator);
    private final User user = new User(1L, "seller", "s@example.com", null, AuthProvider.LOCAL,
            null, null, null, null, Role.USER, AccountStatus.ACTIVE, null, null, null, false, null, null);

    @Test void rejectsImagesForAnOfferOwnedBySomeoneElse() {
        Offer offer = new Offer(9L, "x", "y", null, null, null, null, null, OfferType.SALE,
                OfferStatus.ACTIVE, false, null, 2L, 1L, null, null);
        when(offers.findById(9L)).thenReturn(Optional.of(offer));
        try (MockedStatic<pl.jollycart.db.Db> ignored = DbTestSupport.mockTransactions()) {
            assertThrows(IllegalArgumentException.class, () -> service.uploadImage(9L, user, mock(jakarta.servlet.http.Part.class)));
        }
        verifyNoInteractions(validator, files, images);
    }

    @Test void rejectsReadingImagesForMissingOffer() {
        when(offers.existsById(77L)).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> service.getImagesByOfferId(77L));
        verifyNoInteractions(images);
    }

    @Test void rejectsUnknownImageId() {
        when(images.findById(88L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.getImageById(88L));
    }
}
