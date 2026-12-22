package pl.jollycart.payment;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.stripe.Stripe;

class PaymentSchedulerTest {
    private final OrderDao orders = mock(OrderDao.class);
    private final OrderService service = mock(OrderService.class);
    private String previousKey;

    @BeforeEach void setKey() { previousKey = Stripe.apiKey; Stripe.apiKey = "sk_test_unit"; }
    @AfterEach void restoreKey() { Stripe.apiKey = previousKey; }

    private static PaymentConfig config() {
        PaymentConfig config = mock(PaymentConfig.class);
        when(config.autoDeliverDays()).thenReturn(7);
        return config;
    }

    private void run(PaymentScheduler scheduler) throws Exception {
        var method = PaymentScheduler.class.getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(scheduler);
    }

    @Test void doesNothingWithoutStripeKey() throws Exception {
        Stripe.apiKey = null;
        run(new PaymentScheduler(orders, service, config()));
        verifyNoInteractions(orders, service);
    }

    @Test void dispatchesEachQueueToItsAction() throws Exception {
        when(orders.findIdsPendingExpired(eq(OrderStatus.PENDING_PAYMENT), any())).thenReturn(List.of(1L));
        when(orders.findIdsShipDeadlinePassed(eq(OrderStatus.PAID), any())).thenReturn(List.of(2L));
        when(orders.findIdsShippedBefore(eq(OrderStatus.SHIPPED), any())).thenReturn(List.of(3L));
        when(orders.findIdsConfirmDeadlinePassed(eq(OrderStatus.DELIVERED), any())).thenReturn(List.of(4L));
        LocalDateTime before = LocalDateTime.now();
        run(new PaymentScheduler(orders, service, config()));
        verify(service).expirePending(1L);
        verify(service).refundMissedShipment(2L);
        verify(service).autoDeliver(3L);
        verify(service).autoRelease(4L);
        ArgumentCaptor<LocalDateTime> threshold = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(orders).findIdsShippedBefore(eq(OrderStatus.SHIPPED), threshold.capture());
        org.junit.jupiter.api.Assertions.assertFalse(threshold.getValue().isBefore(before.minusDays(7)));
        org.junit.jupiter.api.Assertions.assertFalse(threshold.getValue().isAfter(LocalDateTime.now().minusDays(7)));
    }

    @Test void failureOfOneOrderDoesNotStopTheRest() throws Exception {
        when(orders.findIdsPendingExpired(eq(OrderStatus.PENDING_PAYMENT), any())).thenReturn(List.of(1L, 2L));
        doThrow(new RuntimeException("boom")).when(service).expirePending(1L);
        run(new PaymentScheduler(orders, service, config()));
        verify(service).expirePending(2L);
    }
}
