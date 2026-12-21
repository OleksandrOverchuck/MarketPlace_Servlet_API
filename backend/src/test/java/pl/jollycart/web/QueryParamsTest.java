package pl.jollycart.web;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class QueryParamsTest {
    @Test void returnsDefaultWhenIntegerParameterIsMissing() {
        Ctx ctx = mock(Ctx.class);
        when(ctx.query("page")).thenReturn(null);
        assertEquals(3, QueryParams.intParam(ctx, "page", 3));
    }
    @Test void rejectsMalformedIntegerParameter() {
        Ctx ctx = mock(Ctx.class);
        when(ctx.query("page")).thenReturn("abc");
        assertThrows(IllegalArgumentException.class, () -> QueryParams.intParam(ctx, "page", 1));
    }
}
