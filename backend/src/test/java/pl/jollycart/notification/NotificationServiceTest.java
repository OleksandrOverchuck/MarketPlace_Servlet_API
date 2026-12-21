package pl.jollycart.notification;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.Executor;
import org.junit.jupiter.api.Test;
import pl.jollycart.message.ConversationDao;
import pl.jollycart.user.*;

class NotificationServiceTest {
    @Test void returnsUnreadCountAndMarksAllAsReadForCurrentUser() {
        NotificationDao notifications=mock(NotificationDao.class);
        NotificationService service=new NotificationService(
                notifications,mock(ConversationDao.class),mock(MessageEmailListener.class),Runnable::run);
        User user=new User(42L,"u","u@example.com",null,AuthProvider.LOCAL,null,null,null,null,
                Role.USER,AccountStatus.ACTIVE,null,null,null,false,null,null);
        when(notifications.countUnread(42L)).thenReturn(3L);
        assertEquals(3L,service.getUnreadCount(user));
        service.markAllAsRead(user);
        verify(notifications).markAllRead(42L);
    }
}
