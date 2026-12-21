package pl.jollycart.message;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import pl.jollycart.support.DbTestSupport;

import pl.jollycart.file.*;
import pl.jollycart.notification.NotificationService;
import pl.jollycart.user.*;

class MessageServiceTest {
    private final MessageDao messages = mock(MessageDao.class);
    private final ConversationDao conversations = mock(ConversationDao.class);
    private final StoredFileDao storedFiles = mock(StoredFileDao.class);
    private final NotificationService notifications = mock(NotificationService.class);
    private final FileService files = mock(FileService.class);
    private final ChatAttachmentValidator validator = mock(ChatAttachmentValidator.class);
    private final MessageService service = new MessageService(messages, conversations, storedFiles, notifications, files, validator);
    private final User user = new User(3L, "user", "u@example.com", null, AuthProvider.LOCAL,
            null, null, null, null, Role.USER, AccountStatus.ACTIVE, null, null, null, false, null, null);

    @Test void refusesCreatingMessageInUnknownConversation() {
        when(conversations.existsById(12L)).thenReturn(false);
        try (MockedStatic<pl.jollycart.db.Db> ignored = DbTestSupport.mockTransactions()) {
            assertThrows(IllegalArgumentException.class,
                    () -> service.createMessage(12L, user, new CreateMessageRequest("Hello")));
        }
        verifyNoInteractions(messages, notifications);
    }

    @Test void refusesMessageFromNonParticipant() {
        when(conversations.existsById(12L)).thenReturn(true);
        when(conversations.isParticipant(12L, user.id())).thenReturn(false);
        try (MockedStatic<pl.jollycart.db.Db> ignored = DbTestSupport.mockTransactions()) {
            assertThrows(IllegalArgumentException.class,
                    () -> service.createMessage(12L, user, new CreateMessageRequest("Hello")));
        }
        verifyNoInteractions(messages, notifications);
    }

    @Test void savesMessageAndCreatesNotificationsForConversationParticipants() {
        when(conversations.existsById(12L)).thenReturn(true);
        when(conversations.isParticipant(12L, user.id())).thenReturn(true);
        Message saved = new Message(44L, 12L, user.id(), "Hello", null, java.time.LocalDateTime.now(),
                java.time.LocalDateTime.now());
        when(messages.insert(12L, user.id(), "Hello", null)).thenReturn(saved);
        try (MockedStatic<pl.jollycart.db.Db> ignored = DbTestSupport.mockTransactions()) {
            MessageResponse response = service.createMessage(12L, user, new CreateMessageRequest("Hello"));
            assertEquals(44L, response.id());
            assertEquals("Hello", response.content());
        }
        verify(notifications).createMessageNotifications(saved, user, null);
    }

    @Test void refusesReadingMessagesWhenUserIsNotParticipant() {
        when(conversations.isParticipant(12L, user.id())).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> service.getConversationMessages(12L, user));
        verifyNoInteractions(messages);
    }
}
