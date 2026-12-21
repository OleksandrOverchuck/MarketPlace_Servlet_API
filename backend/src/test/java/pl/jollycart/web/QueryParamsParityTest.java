package pl.jollycart.web;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import pl.jollycart.payment.OrderStatus;

/** Parsing matrix for integer, long and enum query parameters. */
class QueryParamsParityTest {
    static Stream<Arguments> queryCases() {
        return Stream.of(
            // int: 9 valid, 4 invalid, 1 missing = 14
            Arguments.of("int", "0", 0, false),
            Arguments.of("int", "-0", 0, false),
            Arguments.of("int", "1", 1, false),
            Arguments.of("int", "-1", -1, false),
            Arguments.of("int", " 42 ", 42, false),
            Arguments.of("int", "+7", 7, false),
            Arguments.of("int", "2147483647", Integer.MAX_VALUE, false),
            Arguments.of("int", "-2147483648", Integer.MIN_VALUE, false),
            Arguments.of("int", "0008", 8, false),
            Arguments.of("int", "abc", null, true),
            Arguments.of("int", "1.5", null, true),
            Arguments.of("int", "2147483648", null, true),
            Arguments.of("int", "--1", null, true),
            Arguments.of("int", null, 5, false),
            Arguments.of("long", "0", 0L, false),
            // long: 5 valid, 3 invalid, 1 missing = 9
            Arguments.of("long", "9223372036854775807", Long.MAX_VALUE, false),
            Arguments.of("long", "-9223372036854775808", Long.MIN_VALUE, false),
            Arguments.of("long", " 17 ", 17L, false),
            Arguments.of("long", "+9", 9L, false),
            Arguments.of("long", "x", null, true),
            Arguments.of("long", "9223372036854775808", null, true),
            Arguments.of("long", "1.0", null, true),
            Arguments.of("long", null, null, false),
            // enum: 2 cases
            Arguments.of("enum", "PAID", OrderStatus.PAID, false),
            Arguments.of("enum", "paid", null, true)
        );
    }

    @ParameterizedTest(name = "{0} query value {1}")
    @MethodSource("queryCases")
    void parsesQueryParameters(String kind, String value, Object expected, boolean invalid) {
        Ctx ctx = mock(Ctx.class);
        when(ctx.query("value")).thenReturn(value);
        if (invalid) {
            assertThrows(IllegalArgumentException.class, () -> parse(kind, ctx));
            return;
        }
        assertEquals(expected, parse(kind, ctx));
    }

    private Object parse(String kind, Ctx ctx) {
        return switch (kind) {
            case "int" -> QueryParams.intParam(ctx, "value", 5);
            case "long" -> QueryParams.longParam(ctx, "value");
            case "enum" -> QueryParams.enumParam(ctx, "value", OrderStatus.class);
            default -> throw new AssertionError("Unknown query parser: " + kind);
        };
    }
}
