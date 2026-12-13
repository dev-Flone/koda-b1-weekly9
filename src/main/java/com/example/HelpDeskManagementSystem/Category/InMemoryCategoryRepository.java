package com.example.HelpDeskManagementSystem.Category;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Repository
public class InMemoryCategoryRepository implements CategoryRepository {

    private final ConcurrentNavigableMap<Long, Category> categories = new ConcurrentSkipListMap<>(
            Map.of(
                    1L, new Category(1L, "TEST", "Testing 001"),
                    2L, new Category(2L, "TEST 2", "Testing 002")));

    private final AtomicLong lastId = new AtomicLong(categories.lastKey());

    @PostConstruct
    public void initialize() {
        log.info("Category repository initialized with {} category", categories.size());
    }

    @PreDestroy
    public void shutdown() {
        log.info("Category repository shutting down");
    }

    @Override
    public synchronized Category save(Category category) {

        String normalizedName = normalize(category.getName());

        boolean duplicate = categories.values()
                .stream()
                .anyMatch(exists -> !Objects.equals(exists.getId(), category.getId())
                        && normalize(exists.getName()).equalsIgnoreCase(normalizedName));

        if (duplicate)
            throw new IllegalArgumentException("Category already exists: " + normalizedName);

        category.setName(normalizedName);

        if (category.getId() == null) {
            category.setId(lastId.incrementAndGet());
        } else {
            lastId.accumulateAndGet(category.getId(), Math::max);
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

        String normalizedName = normalize(name);

        return categories.values()
                .stream()
                .anyMatch(category -> category.getName().equalsIgnoreCase(normalizedName));
    }

    @Override
    public boolean existsByNameAndIdNot(String name, Long id) {

        String normalizeName = normalize(name);

        return categories.values()
                .stream()
                .anyMatch(
                        category -> !category.getId().equals(id) && category.getName().equalsIgnoreCase(normalizeName));
    }

    @Override
    public void deleteById(Long id) {
        categories.remove(id);
    }

    // Helper
    private String normalize(String name) {
        return name == null ? "" : name.trim();
    }
}
