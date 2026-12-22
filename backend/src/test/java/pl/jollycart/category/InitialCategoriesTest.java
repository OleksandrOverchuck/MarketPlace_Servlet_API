package pl.jollycart.category;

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
import pl.jollycart.db.Db;
import pl.jollycart.support.DbTestSupport;

class InitialCategoriesTest {
    private final CategoryDao dao = mock(CategoryDao.class);

    private void initialize() {
        try (MockedStatic<Db> tx = DbTestSupport.mockTransactions()) {
            new CategoryService(dao).createInitialCategories();
        }
    }

    @Test void createsAllCategoriesInEmptyDatabase() {
        initialize();
        verify(dao, times(9)).insert(anyString());
        verify(dao).insert("Praca");
    }

    @Test void skipsExistingCategory() {
        when(dao.existsByName("Praca")).thenReturn(true);
        initialize();
        verify(dao, never()).insert("Praca");
        verify(dao, times(8)).insert(anyString());
    }
}
