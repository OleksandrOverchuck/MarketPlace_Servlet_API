package pl.jollycart.domain;
import org.junit.jupiter.api.Test;
import pl.jollycart.payment.OrderStatus;
import static org.junit.jupiter.api.Assertions.*;
class OrderStatusTest { @Test void orderStatesCanBeParsedFromApiValues() { for (OrderStatus status : OrderStatus.values()) assertEquals(status, OrderStatus.valueOf(status.name())); } }
