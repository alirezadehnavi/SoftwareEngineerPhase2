package org.example.service;

import java.util.ArrayList;
import java.util.List;

import org.example.model.Category;
import org.example.model.ShopException;
import org.example.model.User;
import org.example.repository.Repository;

/** Product categories. Only the admin can add one. */
public class CategoryService {

    private final Repository<Category> categoryRepository;
    private final IdGenerator idGenerator;

    public CategoryService(Repository<Category> categoryRepository, IdGenerator idGenerator) {
        this.categoryRepository = categoryRepository;
        this.idGenerator = idGenerator;
    }

    // names must be unique (not case sensitive)
    public Category createCategory(User admin, String name) {
        AccessPolicy.requireAdmin(admin);
        if (isNameTaken(name)) {
            throw new ShopException("Category " + name.trim() + " already exists.");
        }
        Category category = idGenerator.create("C", id -> new Category(id, name));
        categoryRepository.save(category);
        return category;
    }

    public List<Category> getActiveCategories() {
        List<Category> result = new ArrayList<>();
        for (Category category : categoryRepository.findAll()) {
            if (category.isActive()) {
                result.add(category);
            }
        }
        return result;
    }

    public Category findById(String categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ShopException("Category not found."));
    }

    public Category findActiveCategory(String categoryId) {
        Category category = findById(categoryId);
        if (!category.isActive()) {
            throw new ShopException("Category not found.");
        }
        return category;
    }

    private boolean isNameTaken(String name) {
        if (name == null) {
            return false;
        }
        for (Category category : categoryRepository.findAll()) {
            if (category.getName().equalsIgnoreCase(name.trim())) {
                return true;
            }
        }
        return false;
    }
}
