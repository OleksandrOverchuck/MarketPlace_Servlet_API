package pl.jollycart.validation;

import org.junit.jupiter.api.Test;
import pl.jollycart.offer.CreateOfferRequest;
import pl.jollycart.offer.OfferType;
import pl.jollycart.web.RequestValidator;
import pl.jollycart.web.RequestValidationException;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class CreateOfferRequestValidationTest {
    @Test void rejectsMissingTitle() {
        var request = new CreateOfferRequest("", "Opis", BigDecimal.TEN, "Warszawa", OfferType.SALE, 1L, false, null, null, null, null);
        assertThrows(RequestValidationException.class, () -> RequestValidator.validated(request));
    }
    @Test void acceptsValidSaleOffer() {
        var request = new CreateOfferRequest("Rower", "Dobry stan", BigDecimal.TEN, "Warszawa", OfferType.SALE, 1L, false, null, null, null, null);
        assertSame(request, RequestValidator.validated(request));
    }
}
