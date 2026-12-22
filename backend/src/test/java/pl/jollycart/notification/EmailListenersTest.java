package pl.jollycart.notification;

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
import pl.jollycart.payment.OrderPaidEvent;
import pl.jollycart.auth.EmailService;
import pl.jollycart.user.User;
import pl.jollycart.user.UserDao;

class EmailListenersTest {
    private final EmailService email = mock(EmailService.class);
    private final UserDao users = mock(UserDao.class);
    private final MessageEmailEvent message = new MessageEmailEvent("a@b.pl", "ala", "ola", 12L, "Hej", null);
    private final OrderPaidEvent paid = new OrderPaidEvent(5L, 2L, 1L, "Rower",
            new BigDecimal("110"), "pln", LocalDateTime.of(2026, 1, 2, 3, 4), 48);

    private void givenUsers() {
        User seller = mock(User.class);
        User buyer = mock(User.class);
        when(seller.email()).thenReturn("seller@example.com");
        when(seller.nickname()).thenReturn("sprzedawca");
        when(buyer.nickname()).thenReturn("kupujacy");
        when(users.findById(2L)).thenReturn(Optional.of(seller));
        when(users.findById(1L)).thenReturn(Optional.of(buyer));
    }

    @Test void sendsMessageEmailWithChatLink() {
        new MessageEmailListener(email, "http://front").onMessageCreated(message);
        verify(email).sendNewMessageNotification("a@b.pl", "ala", "ola", "Hej", null,
                "http://front/frontend/pages/chat.html?conversationId=12&from=conversations");
    }

    @Test void sendsOrderPaidEmailToSeller() {
        givenUsers();
        new OrderPaidListener(users, email, "http://front").onOrderPaid(paid);
        verify(email).sendOrderPaidNotification("seller@example.com", "sprzedawca", "kupujacy", "Rower",
                "110,00 zł", "2 dni", "02.01.2026 03:04", "http://front/frontend/pages/orders.html?tab=sales");
    }

    @Test void skipsOrderEmailWhenUserIsMissing() {
        new OrderPaidListener(users, email, "http://front").onOrderPaid(paid);
        verifyNoInteractions(email);
    }

    @Test void mailFailureDoesNotPropagate() {
        doThrow(new RuntimeException("smtp")).when(email).sendNewMessageNotification(
                any(), any(), any(), any(), any(), any());
        assertDoesNotThrow(() -> new MessageEmailListener(email, "http://front").onMessageCreated(message));
    }
}
