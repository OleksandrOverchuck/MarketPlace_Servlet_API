package pl.jollycart.offer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import pl.jollycart.admin.ContentCleanupService;
import pl.jollycart.category.Category;
import pl.jollycart.category.CategoryDao;
import pl.jollycart.db.Db;
import pl.jollycart.support.DbTestSupport;
import pl.jollycart.user.User;

class OfferReservationTest {
    private final OfferDao offers = mock(OfferDao.class);
    private final CategoryDao categories = mock(CategoryDao.class);
    private final ContentCleanupService cleanup = mock(ContentCleanupService.class);
    private final OfferService service = new OfferService(offers, categories, id -> true, cleanup);
    private final User owner = mock(User.class);
    private final Offer offer = mock(Offer.class);
    private final UpdateOfferRequest request = mock(UpdateOfferRequest.class);

    @BeforeEach void setUp() {
        when(owner.id()).thenReturn(8L);
        when(offer.userId()).thenReturn(8L);
        when(request.categoryId()).thenReturn(2L);
        when(categories.findById(2L)).thenReturn(Optional.of(new Category(2L, "Dom")));
        when(offers.findById(1L)).thenReturn(Optional.of(offer));
        when(offers.findByIdForUpdate(1L)).thenReturn(Optional.of(offer));
    }

    private void assertUpdateRefused() {
        try (MockedStatic<Db> ignored = DbTestSupport.mockTransactions()) {
            assertThrows(IllegalArgumentException.class, () -> service.updateOffer(1L, owner, request));
        }
        // only the lookup: nothing was written
        verify(offers).findById(1L);
        verify(offers, atMost(1)).findByIdForUpdate(1L);
        verifyNoMoreInteractions(offers);
    }

    @Test void reservedOfferCannotBeEdited() {
        when(offer.status()).thenReturn(OfferStatus.RESERVED);
        assertUpdateRefused();
    }

    @Test void ownerCannotSetReservedStatus() {
        when(offer.status()).thenReturn(OfferStatus.ACTIVE);
        when(request.status()).thenReturn(OfferStatus.RESERVED);
        assertUpdateRefused();
    }

    @Test void reservedOfferCannotBeDeleted() {
        when(offer.status()).thenReturn(OfferStatus.RESERVED);
        try (MockedStatic<Db> ignored = DbTestSupport.mockTransactions()) {
            assertThrows(IllegalArgumentException.class, () -> service.deleteOffer(1L, owner));
        }
        verifyNoInteractions(cleanup);
    }

    @Test void ownerDeletesActiveOffer() {
        when(offer.status()).thenReturn(OfferStatus.ACTIVE);
        try (MockedStatic<Db> ignored = DbTestSupport.mockTransactions()) {
            service.deleteOffer(1L, owner);
        }
        verify(cleanup).deleteOffer(1L);
    }
}
