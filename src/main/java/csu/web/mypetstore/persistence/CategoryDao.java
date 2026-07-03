package csu.web.mypetstore.persistence;

import csu.web.mypetstore.domain.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CategoryDao {

    List<Category> getCategoryList();
    void insertCategory(Category category);
    void updateCategory(Category category);
    void deleteCategory(String categoryId);
    Category getCategory(@Param("categoryId") String categoryId );
}
