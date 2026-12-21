package pl.jollycart.web;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class JsonConfigurationTest {
    @Test void serializesDatesAsIsoStrings() throws Exception {
        assertEquals("\"2026-12-15\"", Json.MAPPER.writeValueAsString(LocalDate.of(2026, 12, 15)));
    }
    @Test void ignoresUnknownPropertiesWhenReadingJson() throws Exception {
        record Payload(String name) {}
        Payload payload = Json.MAPPER.readValue("{\"name\":\"test\",\"extra\":true}", Payload.class);
        assertEquals("test", payload.name());
    }
}
