package pl.jollycart.domain;
import org.junit.jupiter.api.Test;
import pl.jollycart.offer.OfferStatus;
import static org.junit.jupiter.api.Assertions.*;
class OfferStatusTest { @Test void hasActiveStatus() { assertNotNull(OfferStatus.valueOf("ACTIVE")); } }
