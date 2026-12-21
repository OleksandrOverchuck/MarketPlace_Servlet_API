
package pl.jollycart.payment;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import pl.jollycart.notification.OrderPaidListener;
import pl.jollycart.offer.Offer;
import pl.jollycart.offer.OfferDao;
import pl.jollycart.offer.OfferStatus;
import pl.jollycart.offer.OfferType;
import pl.jollycart.support.DbTestSupport;
import pl.jollycart.user.AccountStatus;
import pl.jollycart.user.AuthProvider;
import pl.jollycart.user.Role;
import pl.jollycart.user.User;
import pl.jollycart.user.UserDao;
import pl.jollycart.web.StatusException;

class OrderServiceTest {
    private final OfferDao offers = mock(OfferDao.class);
    private final OrderDao orders = mock(OrderDao.class);
    private final UserDao users = mock(UserDao.class);
    private final SellerAccountService sellerAccounts = mock(SellerAccountService.class);
    private final SellerAccountDao sellerDao = mock(SellerAccountDao.class);

    private final PaymentConfig config = new PaymentConfig(
            "", "", "", "PLN", 10, 48, 24, 7,
            new BigDecimal("3"),
            new BigDecimal("2.00"),
            new BigDecimal("3.3"),
            BigDecimal.ZERO
    );

    private final PriceCalculator calculator = new PriceCalculator(config);

    private final OrderService service = new OrderService(
            offers, orders, users, sellerAccounts, sellerDao,
            calculator, config, "http://localhost",
            mock(OrderPaidListener.class), Runnable::run
    );

    private Offer offer(OfferType type, boolean online, BigDecimal price) {
        return new Offer(
                7L, "Rower", "Opis", price, "Warszawa",
                null, null, null, type, OfferStatus.ACTIVE,
                online, new BigDecimal("10.00"), 2L, 1L, null, null
        );
    }

    @Test
    void quoteReturnsBreakdownForEligibleSale() {
        when(offers.findById(7L))
                .thenReturn(Optional.of(
                        offer(OfferType.SALE, true, new BigDecimal("100.00"))
                ));

        QuoteResponse quote = service.quote(7L);

        assertEquals(7L, quote.offerId());
        assertEquals("pln", quote.currency());
        assertEquals(new BigDecimal("100.00"), quote.itemPrice());
        assertEquals(new BigDecimal("10.00"), quote.shippingCost());
        assertTrue(
                quote.total().compareTo(
                        quote.itemPrice().add(quote.shippingCost())
                ) > 0
        );
    }

    @Test
    void quoteRejectsJobOffers() {
        when(offers.findById(7L))
                .thenReturn(Optional.of(
                        offer(OfferType.JOB, false, new BigDecimal("100"))
                ));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.quote(7L)
        );
    }

    @Test
    void quoteRejectsOffersWithoutOnlinePayments() {
        when(offers.findById(7L))
                .thenReturn(Optional.of(
                        offer(OfferType.SALE, false, new BigDecimal("100"))
                ));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.quote(7L)
        );
    }

    @Test
    void quoteEnforcesMinimumStripeAmount() {
        when(offers.findById(7L))
                .thenReturn(Optional.of(
                        offer(OfferType.SALE, true, new BigDecimal("1.99"))
                ));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.quote(7L)
        );
    }

    @Test
    void onlySellerCanMarkOrderAsShipped() {
        PurchaseOrder order = new PurchaseOrder();
        order.setId(11L);
        order.setBuyerId(1L);
        order.setSellerId(2L);
        order.setStatus(OrderStatus.PAID);

        when(orders.findByIdForUpdate(11L))
                .thenReturn(Optional.of(order));

        User other = new User(
                3L, "other", "o@example.com", null,
                AuthProvider.LOCAL, null, null, null, null,
                Role.USER, AccountStatus.ACTIVE,
                null, null, null, false, null, null
        );

        try (MockedStatic<pl.jollycart.db.Db> ignored =
                     DbTestSupport.mockTransactions()) {

            assertThrows(
                    IllegalArgumentException.class,
                    () -> service.markShipped(other, 11L)
            );
        }

        verify(orders, never()).update(any());
    }

    @Test
    void shipmentCanOnlyBeMarkedForPaidOrder() {
        PurchaseOrder order = new PurchaseOrder();
        order.setId(11L);
        order.setBuyerId(1L);
        order.setSellerId(2L);
        order.setStatus(OrderStatus.PENDING_PAYMENT);

        when(orders.findByIdForUpdate(11L))
                .thenReturn(Optional.of(order));

        User seller = new User(
                2L, "seller", "s@example.com", null,
                AuthProvider.LOCAL, null, null, null, null,
                Role.USER, AccountStatus.ACTIVE,
                null, null, null, false, null, null
        );

        try (MockedStatic<pl.jollycart.db.Db> ignored =
                     DbTestSupport.mockTransactions()) {

            assertThrows(
                    StatusException.class,
                    () -> service.markShipped(seller, 11L)
            );
        }

        verify(orders, never()).update(any());
    }

    @Test
    void quoteRejectsMissingOffer() {
        when(offers.findById(7L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.quote(7L)
        );
    }
}
