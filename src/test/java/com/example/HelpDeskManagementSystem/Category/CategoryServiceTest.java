package com.example.HelpDeskManagementSystem.Category;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.HelpDeskManagementSystem.Exceptions.ResourceNotFoundException;
import com.example.HelpDeskManagementSystem.Mapper.CategoryMapper;
import com.example.HelpDeskManagementSystem.Ticket.TicketRepository;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {
    @Mock
    CategoryRepository categoryRepository;
    @Mock
    TicketRepository ticketRepository;
    @Mock
    CategoryMapper mapper;
    @InjectMocks
    CategoryService categoryService;

    @Test
    void createShouldSaveNewCategory() {
        CreateCategoryRequest request = new CreateCategoryRequest("NETWORK", "Network issues");
        Category entity = new Category(null, "NETWORK", "Network issues");
        Category saved = new Category(3L, "NETWORK", "Network issues");
        CategoryResponse expected = new CategoryResponse(3L, "NETWORK", "Network issues");
        when(categoryRepository.existsByName("NETWORK")).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(categoryRepository.save(entity)).thenReturn(saved);
        when(mapper.toResponse(saved)).thenReturn(expected);

        assertEquals(expected, categoryService.createCategory(request));
        verify(categoryRepository).save(entity);
    }

    @Test
    void createShouldRejectDuplicateName() {
        CreateCategoryRequest request = new CreateCategoryRequest("NETWORK", "Network issues");
        when(categoryRepository.existsByName("NETWORK")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> categoryService.createCategory(request));
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void findByIdShouldReturnCategory() {
        Category category = new Category(1L, "NETWORK", "Network");
        CategoryResponse expected = new CategoryResponse(1L, "NETWORK", "Network");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(mapper.toResponse(category)).thenReturn(expected);
        assertEquals(expected, categoryService.findCategoryById(1L));
    }

    @Test
    void findByIdShouldThrowWhenMissing() {
        when(categoryRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> categoryService.findCategoryById(404L));
    }

    @Test
    void findAllShouldMapCategories() {
        Category category = new Category(1L, "NETWORK", "Network");
        CategoryResponse expected = new CategoryResponse(1L, "NETWORK", "Network");
        when(categoryRepository.findAll()).thenReturn(List.of(category));
        when(mapper.toResponse(category)).thenReturn(expected);
        assertEquals(List.of(expected), categoryService.findAll());
    }

    @Test
    void updateShouldUpdateExistingCategory() {
        Category category = new Category(1L, "OLD", "Old");
        UpdateCategoryRequest request = new UpdateCategoryRequest("NETWORK", "Network issues");
        CategoryResponse expected = new CategoryResponse(1L, "NETWORK", "Network issues");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameAndIdNot("NETWORK", 1L)).thenReturn(false);
        when(categoryRepository.save(category)).thenReturn(category);
        when(mapper.toResponse(category)).thenReturn(expected);

        assertEquals(expected, categoryService.updateCategory(1L, request));
        verify(mapper).updateEntity(category, request);
        verify(categoryRepository).save(category);
    }

    @Test
    void updateShouldThrowWhenCategoryMissing() {
        when(categoryRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> categoryService.updateCategory(
                404L, new UpdateCategoryRequest("NETWORK", "Network")));
    }

    @Test
    void updateShouldRejectDuplicateName() {
        Category category = new Category(1L, "OLD", "Old");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameAndIdNot("NETWORK", 1L)).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> categoryService.updateCategory(
                1L, new UpdateCategoryRequest("NETWORK", "Network")));
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void deleteShouldDeleteUnusedCategory() {
        Category category = new Category(1L, "NETWORK", "Network");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(ticketRepository.findAll()).thenReturn(List.of());
        categoryService.deleteCategory(1L);
        verify(categoryRepository).deleteById(1L);
    }

    @Test
    void deleteShouldRejectCategoryUsedByTicket() {
        Category category = new Category(1L, "NETWORK", "Network");
        com.example.HelpDeskManagementSystem.Ticket.Tickets ticket = new com.example.HelpDeskManagementSystem.Ticket.Tickets();
        ticket.setCategory(category);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(ticketRepository.findAll()).thenReturn(List.of(ticket));

        assertThrows(IllegalArgumentException.class, () -> categoryService.deleteCategory(1L));
        verify(categoryRepository, never()).deleteById(anyLong());
    }

    @Test
    void deleteShouldThrowWhenCategoryMissing() {
        when(categoryRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> categoryService.deleteCategory(404L));
    }
}
