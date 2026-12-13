package com.example.HelpDeskManagementSystem.Controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.example.HelpDeskManagementSystem.Category.CategoryController;
import com.example.HelpDeskManagementSystem.Category.CategoryResponse;
import com.example.HelpDeskManagementSystem.Category.CategoryService;
import com.example.HelpDeskManagementSystem.Category.CreateCategoryRequest;
import com.example.HelpDeskManagementSystem.Category.UpdateCategoryRequest;
import com.example.HelpDeskManagementSystem.Exceptions.GlobalExceptionHandling;
import com.example.HelpDeskManagementSystem.Exceptions.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {
    @Mock
    CategoryService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new CategoryController(service))
                .setControllerAdvice(new GlobalExceptionHandling())
                .setValidator(validator)
                .build();
    }

    @Test
    void createShouldReturn201() throws Exception {
        when(service.createCategory(any(CreateCategoryRequest.class)))
                .thenReturn(new CategoryResponse(3L, "NETWORK", "Network issues"));
        mockMvc.perform(post("/api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"NETWORK","description":"Network issues"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.name").value("NETWORK"));
    }

    @Test
    void createShouldReturn400ForBlankName() throws Exception {
        mockMvc.perform(post("/api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":" ","description":"Network issues"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"));
        verify(service, never()).createCategory(any());
    }

    @Test
    void findAllShouldReturnCategories() throws Exception {
        when(service.findAll()).thenReturn(List.of(
                new CategoryResponse(1L, "NETWORK", "Network"),
                new CategoryResponse(2L, "HARDWARE", "Hardware")));
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void findByIdShouldReturnCategory() throws Exception {
        when(service.findCategoryById(1L))
                .thenReturn(new CategoryResponse(1L, "NETWORK", "Network"));
        mockMvc.perform(get("/api/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("NETWORK"));
    }

    @Test
    void findByIdShouldReturn404WhenMissing() throws Exception {
        when(service.findCategoryById(404L))
                .thenThrow(new ResourceNotFoundException("Category not found"));
        mockMvc.perform(get("/api/categories/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    void updateShouldReturn200() throws Exception {
        when(service.updateCategory(eq(1L), any(UpdateCategoryRequest.class)))
                .thenReturn(new CategoryResponse(1L, "HARDWARE", "Hardware"));
        mockMvc.perform(put("/api/categories/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"HARDWARE","description":"Hardware"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("HARDWARE"));
    }

    @Test
    void deleteShouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/categories/1"))
                .andExpect(status().isNoContent());
        verify(service).deleteCategory(1L);
    }
}
