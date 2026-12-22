package pl.jollycart.offer;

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
import pl.jollycart.admin.ContentCleanupService;
import pl.jollycart.category.Category;
import pl.jollycart.category.CategoryDao;
import pl.jollycart.user.User;

class OfferCrudTest {
    private final OfferDao offers = mock(OfferDao.class);
    private final CategoryDao categories = mock(CategoryDao.class);
    private final OfferService service = new OfferService(
            offers, categories, id -> true, mock(ContentCleanupService.class));
    private final User user = mock(User.class);

    private void identify() {
        when(user.id()).thenReturn(5L);
        when(user.nickname()).thenReturn("jan");
    }

    @Test void createsActiveOffer() {
        identify();
        when(categories.findById(2L)).thenReturn(Optional.of(new Category(2L, "Dom")));
        when(offers.insert(any())).thenReturn(11L);
        CreateOfferRequest request = new CreateOfferRequest("Stół", "Opis", new BigDecimal("100"),
                "Opole", OfferType.SALE, 2L, false, null, null, null, null);
        try (MockedStatic<Db> tx = DbTestSupport.mockTransactions()) {
            assertEquals(11L, service.createOffer(user, request).id());
        }
        ArgumentCaptor<Offer> saved = ArgumentCaptor.forClass(Offer.class);
        verify(offers).insert(saved.capture());
        assertEquals(OfferStatus.ACTIVE, saved.getValue().status());
        assertEquals(5L, saved.getValue().userId());
    }

    @Test void ownerUpdatesOffer() {
        identify();
        Offer offer = mock(Offer.class);
        when(offer.id()).thenReturn(11L);
        when(offer.userId()).thenReturn(5L);
        when(offer.status()).thenReturn(OfferStatus.ACTIVE);
        when(offers.findById(11L)).thenReturn(Optional.of(offer));
        when(categories.findById(2L)).thenReturn(Optional.of(new Category(2L, "Dom")));
        UpdateOfferRequest request = new UpdateOfferRequest("Nowy", "Opis", new BigDecimal("90"),
                "Opole", OfferType.SALE, OfferStatus.ACTIVE, 2L, false, null, null, null, null);
        try (MockedStatic<Db> tx = DbTestSupport.mockTransactions()) {
            assertEquals("Nowy", service.updateOffer(11L, user, request).title());
        }
        verify(offers).update(any());
    }

    @Test void readsOfferByIdAndByUser() {
        OfferResponse response = mock(OfferResponse.class);
        when(offers.findResponseById(11L)).thenReturn(Optional.of(response));
        when(offers.findResponsesByUserId(5L)).thenReturn(List.of(response));
        assertSame(response, service.getOfferById(11L));
        assertEquals(List.of(response), service.getOffersByUser(5L));
        assertThrows(IllegalArgumentException.class, () -> service.getOfferById(12L));
    }
}
