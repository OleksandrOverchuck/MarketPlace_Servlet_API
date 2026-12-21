package pl.jollycart.message;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import pl.jollycart.support.DbTestSupport;
import pl.jollycart.user.*;

class ConversationServiceTest {
    private final ConversationDao conversations = mock(ConversationDao.class);
    private final UserDao users = mock(UserDao.class);
    private final ConversationService service = new ConversationService(conversations, users);
    private final User user = new User(5L, "me", "me@example.com", null, AuthProvider.LOCAL,
            null, null, null, null, Role.USER, AccountStatus.ACTIVE, null, null, null, false, null, null);

    @Test void preventsStartingConversationWithSelf() {
        when(users.findById(5L)).thenReturn(Optional.of(user));
        try (MockedStatic<pl.jollycart.db.Db> ignored = DbTestSupport.mockTransactions()) {
            assertThrows(IllegalArgumentException.class, () -> service.createConversation(user, 5L, 90L));
        }
        verifyNoInteractions(conversations);
    }

    @Test void requiresParticipantToReadConversation() {
        when(conversations.isParticipant(10L, user.id())).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> service.getConversation(10L, user));
        verify(conversations, never()).findById(anyLong());
    }
}
