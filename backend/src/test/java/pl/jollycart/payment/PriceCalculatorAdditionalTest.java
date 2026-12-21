package pl.jollycart.payment;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class PriceCalculatorAdditionalTest {
 @Test void treatsMissingShippingAsZero() {
  PaymentConfig config = new PaymentConfig("", "", "", "pln", 30, 48, 24, 7, new BigDecimal("3"), new BigDecimal("2.00"), new BigDecimal("3.3"), new BigDecimal("0.00"));
  var result = new PriceCalculator(config).calculate(new BigDecimal("10.00"), null);
  assertEquals(new BigDecimal("0.00"), result.shippingCost());
  assertEquals(new BigDecimal("10.00"), result.sellerPayout());
 }
}
