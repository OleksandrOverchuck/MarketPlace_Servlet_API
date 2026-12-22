package pl.jollycart.auth;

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
import jakarta.mail.MessagingException;
import jakarta.mail.Transport;
import jakarta.mail.internet.MimeMessage;
import pl.jollycart.config.AppConfig;

class EmailServiceTest {
    private static EmailService service() {
        AppConfig config = mock(AppConfig.class);
        when(config.mailHost()).thenReturn("localhost");
        when(config.mailPort()).thenReturn(2525);
        when(config.mailFrom()).thenReturn("noreply@jollycart.pl");
        return new EmailService(config);
    }

    private static MimeMessage sent(Runnable action) throws Exception {
        try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
            action.run();
            ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
            transport.verify(() -> Transport.send(captor.capture()));
            return captor.getValue();
        }
    }

    @Test void sendsVerificationCode() throws Exception {
        MimeMessage mail = sent(() -> service().sendVerificationCode("a@b.pl", "123456", 15));
        assertEquals("a@b.pl", mail.getAllRecipients()[0].toString());
        assertTrue(mail.getContent().toString().contains("123456"));
    }

    @Test void shortensMessagePreviewAndCleansSubject() throws Exception {
        MimeMessage mail = sent(() -> service().sendNewMessageNotification(
                "a@b.pl", "ala", "ola\r\nBcc", "x".repeat(600), "cv.pdf", "http://chat"));
        assertFalse(mail.getSubject().contains("\n"));
        String body = mail.getContent().toString();
        assertTrue(body.contains("x".repeat(500) + "..."));
        assertFalse(body.contains("x".repeat(501)));
        assertTrue(body.contains("cv.pdf") && body.contains("http://chat"));
    }

    @Test void sendsOrderDetails() throws Exception {
        MimeMessage mail = sent(() -> service().sendOrderPaidNotification(
                "a@b.pl", "ala", "ola", "Rower", "110,00 zł", "2 dni", "02.01.2026", "http://orders"));
        String body = mail.getContent().toString();
        assertTrue(body.contains("Rower") && body.contains("110,00 zł") && body.contains("http://orders"));
    }

    @Test void wrapsTransportFailure() {
        try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
            transport.when(() -> Transport.send(any(MimeMessage.class))).thenThrow(new MessagingException("down"));
            assertThrows(EmailSendException.class, () -> service().sendVerificationCode("a@b.pl", "1", 15));
        }
    }
}
