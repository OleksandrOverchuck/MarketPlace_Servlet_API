package pl.jollycart.offer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import pl.jollycart.support.DbTestSupport;

import pl.jollycart.admin.ContentCleanupService;
import pl.jollycart.category.CategoryDao;
import pl.jollycart.user.*;

class OfferServiceTest {
    private final OfferDao offers = mock(OfferDao.class);
    private final CategoryDao categories = mock(CategoryDao.class);
    private final ContentCleanupService cleanup = mock(ContentCleanupService.class);
    private final OfferService service = new OfferService(offers, categories, id -> true, cleanup);

    @Test void trimsAndLowercasesSearchTermsBeforeDaoCall() {
        try (MockedStatic<pl.jollycart.db.Db> ignored = DbTestSupport.mockTransactions()) {
            service.searchOffers("  ROWER ", " Krakow ", 3L, OfferType.SALE,
                    new BigDecimal("10"), new BigDecimal("100"), 2, 20);
        }
        verify(offers).search("%rower%", "%krakow%", 3L, OfferType.SALE,
                new BigDecimal("10"), new BigDecimal("100"), 2, 20);
    }

    @Test void convertsBlankSearchTermsToNoFilter() {
        try (MockedStatic<pl.jollycart.db.Db> ignored = DbTestSupport.mockTransactions()) {
            service.searchOffers("  ", null, null, null, null, null, 0, 20);
        }
        verify(offers).search(null, null, null, null, null, null, 0, 20);
    }

    @Test void limitsPagingParametersBeforeDaoCall() {
        try (MockedStatic<pl.jollycart.db.Db> ignored = DbTestSupport.mockTransactions()) {
            service.searchOffers(null, null, null, null, null, null, -1, 1000);
        }
        verify(offers).search(null, null, null, null, null, null, 0, 100);
    }

    @Test void refusesOnlinePaymentForJobOffers() {
        User seller = new User(8L, "seller", "s@example.com", null, AuthProvider.LOCAL,
                null, null, null, null, Role.USER, AccountStatus.ACTIVE, null, null, null, false, null, null);
        CreateOfferRequest request = new CreateOfferRequest("Praca", "Opis", new BigDecimal("100"),
                "Warszawa", OfferType.JOB, 2L, true, null, null, null, null);
        when(categories.findById(2L)).thenReturn(java.util.Optional.of(new pl.jollycart.category.Category(2L, "Praca")));
        try (MockedStatic<pl.jollycart.db.Db> ignored = DbTestSupport.mockTransactions()) {
            assertThrows(IllegalArgumentException.class, () -> service.createOffer(seller, request));
        }
        verify(offers, never()).insert(any());
    }

    @Test void refusesEditingOfferOwnedByAnotherUser() {
        User current = new User(8L, "buyer", "b@example.com", null, AuthProvider.LOCAL,
                null, null, null, null, Role.USER, AccountStatus.ACTIVE, null, null, null, false, null, null);
        Offer existing = new Offer(4L, "Rower", "Opis", BigDecimal.TEN, "Warszawa", null, null, null,
                OfferType.SALE, OfferStatus.ACTIVE, false, null, 9L, 2L, null, null);
        UpdateOfferRequest request = new UpdateOfferRequest("Nowy", "Opis", BigDecimal.TEN, "Warszawa",
                OfferType.SALE, OfferStatus.ACTIVE, 2L, false, null, null, null, null);
        when(offers.findById(4L)).thenReturn(java.util.Optional.of(existing));
        try (MockedStatic<pl.jollycart.db.Db> ignored = DbTestSupport.mockTransactions()) {
            assertThrows(IllegalArgumentException.class, () -> service.updateOffer(4L, current, request));
        }
        verify(offers, never()).update(any());
    }

    @Test void delegatesActiveOfferCount() {
        when(offers.countActive()).thenReturn(17L);
        assertEquals(17L, service.countActiveOffers());
    }
}
