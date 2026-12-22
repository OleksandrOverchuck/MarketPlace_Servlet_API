package pl.jollycart.message;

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
import java.nio.file.Path;
import pl.jollycart.file.ChatAttachmentValidator;
import pl.jollycart.file.FileService;
import pl.jollycart.file.StoredFile;
import pl.jollycart.file.StoredFileDao;
import pl.jollycart.notification.NotificationService;
import pl.jollycart.user.User;

class MessageAttachmentTest {
    private final MessageDao messages = mock(MessageDao.class);
    private final ConversationDao conversations = mock(ConversationDao.class);
    private final StoredFileDao storedFiles = mock(StoredFileDao.class);
    private final NotificationService notifications = mock(NotificationService.class);
    private final FileService files = mock(FileService.class);
    private final ChatAttachmentValidator validator = mock(ChatAttachmentValidator.class);
    private final MessageService service = new MessageService(
            messages, conversations, storedFiles, notifications, files, validator);
    private final Part file = mock(Part.class);
    private final StoredFile stored = new StoredFile(30L, "a.pdf", "s.pdf", "application/pdf", 3L, null);
    private final User user = mock(User.class);

    private void identify() {
        when(user.id()).thenReturn(5L);
        when(user.nickname()).thenReturn("jan");
    }

    private void givenParticipant() {
        identify();
        when(conversations.existsById(12L)).thenReturn(true);
        when(conversations.isParticipant(12L, 5L)).thenReturn(true);
    }

    private void givenValidFile() {
        ChatAttachmentValidator.ValidatedAttachment validated =
                new ChatAttachmentValidator.ValidatedAttachment("a.pdf", "application/pdf");
        when(validator.validate(file)).thenReturn(validated);
        when(files.storeFile(file)).thenReturn("s.pdf");
        when(file.getSize()).thenReturn(3L);
        when(storedFiles.insert("a.pdf", "s.pdf", "application/pdf", 3L)).thenReturn(stored);
    }

    private static Message message(long conversationId, Long attachmentId) {
        return new Message(44L, conversationId, 5L, "", attachmentId, LocalDateTime.now(), LocalDateTime.now());
    }

    @Test void savesAttachmentMessage() {
        givenParticipant();
        givenValidFile();
        Message saved = message(12L, 30L);
        when(messages.insert(12L, 5L, "opis", 30L)).thenReturn(saved);
        try (MockedStatic<Db> tx = DbTestSupport.mockTransactions()) {
            assertEquals(44L, service.createAttachmentMessage(12L, user, file, " opis ").id());
        }
        verify(notifications).createMessageNotifications(saved, user, stored);
    }

    @Test void deletesStoredFileWhenSaveFails() {
        givenParticipant();
        givenValidFile();
        when(messages.insert(12L, 5L, "", 30L)).thenThrow(new RuntimeException("db"));
        try (MockedStatic<Db> tx = DbTestSupport.mockTransactions()) {
            assertThrows(RuntimeException.class, () -> service.createAttachmentMessage(12L, user, file, null));
        }
        verify(files).deleteFile("s.pdf");
    }

    @Test void invalidInputIsNeverStored() {
        givenParticipant();
        assertThrows(IllegalArgumentException.class,
                () -> service.createAttachmentMessage(12L, user, file, "x".repeat(5001)));
        when(validator.validate(file)).thenThrow(new IllegalArgumentException("type"));
        assertThrows(IllegalArgumentException.class,
                () -> service.createAttachmentMessage(12L, user, file, null));
        verifyNoInteractions(files, messages);
    }

    @Test void participantDownloadsAttachment() {
        givenParticipant();
        when(messages.findById(44L)).thenReturn(Optional.of(message(12L, 30L)));
        when(storedFiles.findById(30L)).thenReturn(Optional.of(stored));
        when(files.loadFile("s.pdf")).thenReturn(Path.of("s.pdf"));
        assertEquals(Path.of("s.pdf"), service.getAttachment(12L, 44L, user).path());
    }

    @Test void refusesAttachmentAccess() {
        identify();
        assertThrows(IllegalArgumentException.class, () -> service.getAttachment(12L, 44L, user));
        verifyNoInteractions(messages, files);
        when(conversations.isParticipant(12L, 5L)).thenReturn(true);
        when(messages.findById(44L)).thenReturn(Optional.of(message(99L, 30L)));
        assertThrows(IllegalArgumentException.class, () -> service.getAttachment(12L, 44L, user));
        verifyNoInteractions(files);
    }
}
