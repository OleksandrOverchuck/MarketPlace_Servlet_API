package pl.jollycart.file;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import jakarta.servlet.http.Part;
import java.io.ByteArrayInputStream;

class FileServiceTest {
    @TempDir Path directory;

    private static Part part() throws Exception {
        Part part = mock(Part.class);
        when(part.getSize()).thenReturn(3L);
        when(part.getSubmittedFileName()).thenReturn("cv.pdf");
        when(part.getInputStream()).thenReturn(new ByteArrayInputStream("abc".getBytes()));
        return part;
    }

    @Test void storesLoadsAndDeletesFile() throws Exception {
        FileService service = new FileService(directory.toString());
        String name = service.storeFile(part());
        assertTrue(name.endsWith(".pdf"));
        assertEquals("abc", Files.readString(service.loadFile(name)));
        service.deleteFile(name);
        assertFalse(Files.exists(directory.resolve(name)));
    }

    @Test void rejectsPathsOutsideUploadDirectory() {
        FileService service = new FileService(directory.toString());
        assertThrows(IllegalArgumentException.class, () -> service.loadFile("../secret.txt"));
        assertThrows(IllegalArgumentException.class, () -> service.deleteFile("../secret.txt"));
    }

    @Test void rejectsMissingAndEmptyInput() {
        FileService service = new FileService(directory.toString());
        assertThrows(IllegalArgumentException.class, () -> service.storeFile(null));
        assertThrows(IllegalArgumentException.class, () -> service.loadFile("missing.pdf"));
        assertDoesNotThrow(() -> service.deleteFile(" "));
    }
}
