package pl.jollycart.file;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import jakarta.servlet.http.Part;
import org.junit.jupiter.api.Test;

class CvFileServiceTest {
    @Test void rejectsNonPdfBeforeSaving() {
        FileService files=mock(FileService.class); StoredFileDao dao=mock(StoredFileDao.class);
        Part p=mock(Part.class); when(p.getSize()).thenReturn(100L);
        when(p.getContentType()).thenReturn("image/png"); when(p.getSubmittedFileName()).thenReturn("cv.png");
        assertThrows(IllegalArgumentException.class,()->new CvFileService(files,dao).storeCv(p));
        verifyNoInteractions(files,dao);
    }
    @Test void rejectsFilesOverFiveMegabytes() {
        Part p=mock(Part.class); when(p.getSize()).thenReturn(5L*1024*1024+1);
        assertThrows(IllegalArgumentException.class,()->new CvFileService(mock(FileService.class),mock(StoredFileDao.class)).storeCv(p));
    }
}
