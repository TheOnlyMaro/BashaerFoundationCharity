package org.bashaer.bashaerfoundationcharity;

import org.bashaer.bashaerfoundationcharity.dao.CategoryDao;
import org.bashaer.bashaerfoundationcharity.model.CategoryItem;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CategoryAndLookupTest {

    @Test
    public void testDefaultCategoriesSeeded() {
        List<CategoryItem> categories = CategoryDao.getAllCategories();

        boolean foundAnyAll = false;
        boolean foundOther = false;

        for (CategoryItem item : categories) {
            if ("Any/All".equals(item.getName())) {
                foundAnyAll = true;
            }
            if ("Other".equals(item.getName())) {
                foundOther = true;
            }
        }

        assertTrue(foundAnyAll, "Database must contain default 'Any/All' category.");
        assertTrue(foundOther, "Database must contain default 'Other' category.");
    }

    @Test
    public void testCategoryCrud() {
        CategoryDao.getAllCategories(); // creates the table on first use
        assertTrue(CategoryDao.addCategory("Test category", "test"));
        assertFalse(CategoryDao.addCategory("Test category", "test"));
        assertFalse(CategoryDao.addCategory("test CATEGORY", "test"));

        int id = CategoryDao.getAllCategories().getLast().getId();
        CategoryDao.updateDescription(id, "changed");
        assertEquals("changed", CategoryDao.getAllCategories().getLast().getDescription());
        assertTrue(CategoryDao.deleteCategory(id));
    }
}
