package com.shopsphere.shopsphere.categories;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CategoryService  {
    Category createCategory(Category category);
    List<Category> getAllCategories();
    Category getCategoryById(Integer id);
    Category updateCategoryById(Integer id,Category category);
    void deleteCategory(Integer id);

}
