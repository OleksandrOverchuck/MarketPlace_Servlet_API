package pl.jollycart.domain;
import org.junit.jupiter.api.Test;
import pl.jollycart.offer.OfferType;
import static org.junit.jupiter.api.Assertions.*;
class OfferTypeTest { @Test void exposesSaleAndJobTypes() { assertNotNull(OfferType.valueOf("SALE")); assertNotNull(OfferType.valueOf("JOB")); } }
