package com.example.HelpDeskManagementSystem.Category;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

import org.springframework.stereotype.Repository;

@Repository
public class InMemoryCategoryRepository implements CategoryRepository {

    private final ConcurrentNavigableMap<Long, Category> categories = new ConcurrentSkipListMap<>(
            Map.of(
                    1L, new Category(1L, "TEST", "Testing 001"),
                    2L, new Category(2L, "TEST 2", "Testing 002")));

    private Long nextId = 1L;

    @Override
    public Category save(Category category) {
        if (category.getId() == null) {
            category.setId(nextId++);
        }

        categories.put(category.getId(), category);

        return category;
    }

    @Override
    public Optional<Category> findById(Long id) {
        return Optional.ofNullable(categories.get(id));
    }

    @Override
    public List<Category> findAll() {
        return new ArrayList<>(categories.values());
    }

    @Override
    public boolean existsByName(String name) {
        return categories.values()
                .stream()
                .anyMatch(category -> category.getName().equalsIgnoreCase(name));
    }

    @Override
    public boolean existsByNameAndIdNot(String name, Long id) {
        return categories.values()
                .stream()
                .anyMatch(category -> !category.getId().equals(id) && category.getName().equalsIgnoreCase(name.trim()));
    }

    @Override
    public void deleteById(Long id) {
        categories.remove(id);
    }

}
