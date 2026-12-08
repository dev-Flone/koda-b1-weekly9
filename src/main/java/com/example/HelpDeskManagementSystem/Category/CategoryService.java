package com.example.HelpDeskManagementSystem.Category;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.HelpDeskManagementSystem.Exceptions.ResourceNotFoundException;
import com.example.HelpDeskManagementSystem.Mapper.CategoryMapper;
import com.example.HelpDeskManagementSystem.Ticket.TicketRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final TicketRepository ticketRepository;
    private final CategoryMapper mapper;

    // Create
    public CategoryResponse createCategory(CreateCategoryRequest request) {

        if (categoryRepository.existsByName(request.name()))
            throw new IllegalArgumentException("Category already exists: " + request.name());

        Category category = mapper.toEntity(request);

        Category savedCategory = categoryRepository.save(category);

        return mapper.toResponse(savedCategory);

    }

    // Find by Id
    public CategoryResponse findCategoryById(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));

        return mapper.toResponse(category);

    }

    // Find All
    public List<CategoryResponse> findAll() {

        return categoryRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();

    }

    // Update
    public CategoryResponse updateCategory(Long id, UpdateCategoryRequest request) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));

        if (categoryRepository.existsByNameAndIdNot(request.name(), id))
            throw new IllegalArgumentException("Category already exists: " + request.name());

        mapper.updateEntity(category, request);

        Category updateCategory = categoryRepository.save(category);

        return mapper.toResponse(updateCategory);

    }

    // Delete
    public void deleteCategory(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));

        boolean isUsed = ticketRepository.findAll()
                .stream()
                .anyMatch(ticket -> ticket.getCategory().getId().equals(category.getId()));

        if (isUsed)
            throw new IllegalArgumentException("Cannot delete category because it is being used by tickets");

        categoryRepository.deleteById(id);

    }
}
