package pl.jollycart.file;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.ByteArrayInputStream;
import jakarta.servlet.http.Part;
import org.junit.jupiter.api.Test;

class ImageFileValidatorTest {
    @Test void acceptsValidPng() throws Exception {
        byte[] png={(byte)0x89,0x50,0x4e,0x47,0x0d,0x0a,0x1a,0x0a};
        Part p=mock(Part.class); when(p.getSize()).thenReturn(8L);
        when(p.getContentType()).thenReturn("image/png"); when(p.getSubmittedFileName()).thenReturn("image.png");
        when(p.getInputStream()).thenReturn(new ByteArrayInputStream(png));
        assertDoesNotThrow(()->new ImageFileValidator().validate(p,1024));
    }
    @Test void rejectsSpoofedImageAndEmptyFile() throws Exception {
        Part p=mock(Part.class); when(p.getSize()).thenReturn(8L);
        when(p.getContentType()).thenReturn("image/png"); when(p.getSubmittedFileName()).thenReturn("image.png");
        when(p.getInputStream()).thenReturn(new ByteArrayInputStream("not image".getBytes()));
        assertThrows(IllegalArgumentException.class,()->new ImageFileValidator().validate(p,1024));
        Part empty=mock(Part.class); when(empty.getSize()).thenReturn(0L);
        assertThrows(IllegalArgumentException.class,()->new ImageFileValidator().validate(empty,1024));
    }
}
