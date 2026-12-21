package pl.jollycart.domain;
import org.junit.jupiter.api.Test;
import pl.jollycart.notification.NotificationType;
import static org.junit.jupiter.api.Assertions.*;
class NotificationTypeTest { @Test void notificationTypesRoundTripByName() { for (var type : NotificationType.values()) assertEquals(type, NotificationType.valueOf(type.name())); } }
