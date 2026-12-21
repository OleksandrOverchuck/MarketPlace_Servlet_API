package pl.jollycart.offer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class OfferPagingTest {

    @Test
    void sizeHasDefaultAndUpperLimit() {
        assertEquals(20, OfferPaging.size(0));
        assertEquals(20, OfferPaging.size(-5));
        assertEquals(7, OfferPaging.size(7));
        assertEquals(100, OfferPaging.size(1000));
    }

    @Test
    void pageIsNeverNegativeAndOffsetFitsInInt() {
        assertEquals(0, OfferPaging.page(-1, 20));
        assertEquals(3, OfferPaging.page(3, 20));
        assertEquals(Integer.MAX_VALUE / 20, OfferPaging.page(Integer.MAX_VALUE, 20));
    }
}
