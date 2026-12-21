package pl.jollycart.dispute;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import pl.jollycart.file.*;
import pl.jollycart.payment.*;
import pl.jollycart.user.*;

class DisputeServiceTest {
    private final OrderDisputeDao disputes = mock(OrderDisputeDao.class);
    private final DisputeImageDao images = mock(DisputeImageDao.class);
    private final OrderDao orders = mock(OrderDao.class);
    private final UserDao users = mock(UserDao.class);
    private final OrderService orderService = mock(OrderService.class);
    private final FileService files = mock(FileService.class);
    private final ImageFileValidator validator = mock(ImageFileValidator.class);
    private final DisputeService service = new DisputeService(disputes, images, orders, users,
            orderService, files, validator);
    private final User buyer = new User(1L, "buyer", "b@example.com", null, AuthProvider.LOCAL,
            null, null, null, null, Role.USER, AccountStatus.ACTIVE, null, null, null, false, null, null);

    @Test void requiresNonBlankTitle() {
        assertThrows(IllegalArgumentException.class, () -> service.openDispute(buyer, 1L, "  ", "Opis", List.of()));
        verifyNoInteractions(orderService, disputes, files);
    }

    @Test void requiresNonBlankDescription() {
        assertThrows(IllegalArgumentException.class, () -> service.openDispute(buyer, 1L, "Problem", " ", List.of()));
        verifyNoInteractions(orderService, disputes, files);
    }

    @Test void enforcesTitleAndDescriptionLimits() {
        assertThrows(IllegalArgumentException.class,
                () -> service.openDispute(buyer, 1L, "x".repeat(151), "Opis", List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> service.openDispute(buyer, 1L, "Problem", "x".repeat(2001), List.of()));
    }

    @Test void rejectsMoreThanFiveImagesBeforeStartingTransaction() {
        jakarta.servlet.http.Part part = mock(jakarta.servlet.http.Part.class);
        when(part.getSize()).thenReturn(1L);
        assertThrows(IllegalArgumentException.class, () -> service.openDispute(buyer, 1L,
                "Problem", "Opis", List.of(part, part, part, part, part, part)));
        verifyNoInteractions(orderService, disputes, files, validator);
    }
}
