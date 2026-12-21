package pl.jollycart.web;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ContentDispositionTest {
    @Test void createsAttachmentHeader() {
        String value = ContentDisposition.of(false, "report.pdf");
        assertTrue(value.startsWith("attachment;"));
        assertTrue(value.contains("filename=\"report.pdf\""));
    }
    @Test void encodesUnicodeFilenameAsUtf8() {
        String value = ContentDisposition.of(true, "zażółć.pdf");
        assertTrue(value.startsWith("inline;"));
        assertTrue(value.contains("filename*=UTF-8''"));
        assertTrue(value.contains("%C5%BC"));
    }
}
