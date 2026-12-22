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
import pl.jollycart.user.User;
import pl.jollycart.user.UserDao;

class ConversationListTest {
    private final ConversationDao conversations = mock(ConversationDao.class);
    private final UserDao users = mock(UserDao.class);
    private final ConversationService service = new ConversationService(conversations, users);
    private final User user = mock(User.class);

    private void identify() {
        when(user.id()).thenReturn(5L);
        when(user.nickname()).thenReturn("jan");
    }

    @Test void listsOwnConversations() {
        identify();
        LocalDateTime now = LocalDateTime.now();
        when(conversations.findByParticipantUserId(5L)).thenReturn(List.of(new Conversation(10L, 1L, now, now)));
        var result = service.getUserConversations(user);
        assertEquals(10L, result.get(0).id());
        assertTrue(result.get(0).participants().isEmpty());
    }

    @Test void createsConversationWithBothParticipants() {
        identify();
        User other = mock(User.class);
        when(other.id()).thenReturn(6L);
        when(users.findById(6L)).thenReturn(Optional.of(other));
        when(conversations.insert(eq(1L), any())).thenReturn(10L);
        try (MockedStatic<Db> tx = DbTestSupport.mockTransactions()) {
            assertEquals(10L, service.createConversation(user, 6L, 1L).id());
        }
        verify(conversations).insertParticipant(eq(10L), eq(5L), any());
        verify(conversations).insertParticipant(eq(10L), eq(6L), any());
    }
}
