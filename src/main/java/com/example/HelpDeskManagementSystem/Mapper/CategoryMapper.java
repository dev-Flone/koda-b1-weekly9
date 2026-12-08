package com.example.HelpDeskManagementSystem.Mapper;

import org.springframework.stereotype.Component;

import com.example.HelpDeskManagementSystem.Category.Category;
import com.example.HelpDeskManagementSystem.Category.CategoryResponse;
import com.example.HelpDeskManagementSystem.Category.CreateCategoryRequest;
import com.example.HelpDeskManagementSystem.Category.UpdateCategoryRequest;

@Component
public class CategoryMapper {

    public Category toEntity(CreateCategoryRequest request) {
        Category category = new Category();
        category.setName(request.name());
        category.setDescription(request.description());
        return category;
    }

    public void updateEntity(Category category, UpdateCategoryRequest request) {
        category.setName(request.name());
        category.setDescription(request.description());
    }

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription());
    }
}
