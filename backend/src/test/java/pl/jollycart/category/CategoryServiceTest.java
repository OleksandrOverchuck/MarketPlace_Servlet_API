package pl.jollycart.category;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class CategoryServiceTest {
    @Test void returnsCategoriesFromDao() {
        CategoryDao dao=mock(CategoryDao.class);
        List<Category> expected=List.of(new Category(1L,"Elektronika"),new Category(2L,"Dom"));
        when(dao.findAllOrderByName()).thenReturn(expected);
        assertEquals(expected,new CategoryService(dao).getAllCategories());
    }
}
