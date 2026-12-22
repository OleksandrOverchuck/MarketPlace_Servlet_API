package pl.jollycart.admin;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import pl.jollycart.db.Db;
import pl.jollycart.file.FileService;
import pl.jollycart.user.User;

/** Records SQL instead of running it; after-commit actions are held back until commit(). */
class ContentCleanupServiceTest {
    private final FileService files = mock(FileService.class);
    private final ContentCleanupService service = new ContentCleanupService(files);
    private final List<String> updates = new ArrayList<>();
    private final List<Runnable> afterCommit = new ArrayList<>();
    private MockedStatic<Db> db;

    @BeforeEach void mockDb() {
        db = mockStatic(Db.class, invocation -> {
            switch (invocation.getMethod().getName()) {
                case "inTransaction" -> {
                    Object work = invocation.getArgument(0);
                    if (work instanceof Supplier<?> supplier) return supplier.get();
                    ((Runnable) work).run();
                    return null;
                }
                case "list" -> { return rows(invocation.getArgument(0)); }
                case "update" -> { updates.add(invocation.getArgument(0)); return 1; }
                case "afterCommit" -> { afterCommit.add(invocation.getArgument(0)); return null; }
                default -> throw new AssertionError("Unexpected Db call: " + invocation.getMethod().getName());
            }
        });
    }

    @AfterEach void close() { db.close(); }

    private static List<?> rows(String sql) {
        if (sql.startsWith("SELECT id FROM offers")) return List.of(10L);
        if (sql.startsWith("SELECT conversation_id")) return List.of(20L);
        if (sql.contains("FROM offer_images")) return List.of("image.png");
        if (sql.contains("attachment_id FROM messages")) return List.of(30L);
        if (sql.contains("cv_file_id FROM job_applications")) return List.of(40L);
        if (sql.contains("FROM stored_files")) return List.of("stored.pdf");
        return List.of();
    }

    private int position(String prefix) {
        for (int i = 0; i < updates.size(); i++) {
            if (updates.get(i).startsWith(prefix)) return i;
        }
        return fail("No statement: " + prefix);
    }

    private void commit() { afterCommit.forEach(Runnable::run); }

    @Test void deletesOfferDependenciesBeforeOfferAndFilesAfterCommit() {
        service.deleteOffer(10L);
        int offer = position("DELETE FROM offers");
        assertTrue(position("DELETE FROM offer_images") < offer);
        assertTrue(position("DELETE FROM job_applications") < offer);
        verifyNoInteractions(files);
        commit();
        verify(files).deleteFile("image.png");
        verify(files).deleteFile("stored.pdf");
    }

    @Test void deletesAllUserDataAndAvatar() {
        User user = mock(User.class);
        when(user.id()).thenReturn(5L);
        when(user.avatarUrl()).thenReturn("/api/users/avatar/face.png");
        service.deleteUser(user);
        int account = position("DELETE FROM users");
        for (String table : List.of("notifications", "messages", "conversation_participants",
                "conversations", "job_applications", "offer_images", "offers", "user_ratings")) {
            assertTrue(position("DELETE FROM " + table + " ") < account, table);
        }
        commit();
        verify(files).deleteFile("face.png");
        verify(files).deleteFile("image.png");
        verify(files).deleteFile("stored.pdf");
    }

    @Test void fileDeletionFailureDoesNotBlockOtherFiles() {
        doThrow(new RuntimeException("disk")).when(files).deleteFile("image.png");
        service.deleteOffer(10L);
        assertDoesNotThrow(this::commit);
        verify(files).deleteFile("stored.pdf");
    }
}
