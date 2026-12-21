package pl.jollycart.file;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.ByteArrayInputStream;
import jakarta.servlet.http.Part;
import org.junit.jupiter.api.Test;

class ChatAttachmentValidatorTest {
    private Part part(String name, byte[] bytes) throws Exception {
        Part p=mock(Part.class);
        when(p.getSize()).thenReturn((long)bytes.length);
        when(p.getSubmittedFileName()).thenReturn(name);
        when(p.getInputStream()).thenReturn(new ByteArrayInputStream(bytes));
        return p;
    }
    @Test void acceptsPdfAndSanitizesPath() throws Exception {
        Part p=part("C:\\\\fakepath\\\\cv.pdf","%PDF-1.7".getBytes());
        var result=new ChatAttachmentValidator().validate(p);
        assertEquals("cv.pdf",result.fileName());
        assertEquals("application/pdf",result.contentType());
    }
    @Test void rejectsExtensionSignatureMismatch() throws Exception {
        Part p=part("malware.pdf","not a pdf".getBytes());
        assertThrows(IllegalArgumentException.class,()->new ChatAttachmentValidator().validate(p));
    }
    @Test void rejectsOversizedAndUnsupportedFiles() throws Exception {
        Part large=mock(Part.class); when(large.getSize()).thenReturn(ChatAttachmentValidator.MAX_FILE_SIZE+1);
        assertThrows(IllegalArgumentException.class,()->new ChatAttachmentValidator().validate(large));
        Part exe=part("run.exe",new byte[]{1,2,3,4});
        assertThrows(IllegalArgumentException.class,()->new ChatAttachmentValidator().validate(exe));
    }
}
