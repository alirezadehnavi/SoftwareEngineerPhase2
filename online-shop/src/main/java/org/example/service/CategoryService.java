package org.example.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.example.model.Category;
import org.example.model.ShopException;
import org.example.model.User;

public class CategoryService {

    private final Map<String, Category> categories = new LinkedHashMap<>();
    private final IdGenerator idGenerator;

    public CategoryService(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    // names must be unique (not case sensitive)
    public Category createCategory(User admin, String name) {
        AccessPolicy.requireAdmin(admin);
        if (isNameTaken(name)) {
            throw new ShopException("Category " + name.trim() + " already exists.");
        }
        Category category = idGenerator.create("C", id -> new Category(id, name));
        categories.put(category.getId(), category);
        return category;
    }

    public List<Category> getActiveCategories() {
        List<Category> result = new ArrayList<>();
        for (Category category : categories.values()) {
            if (category.isActive()) {
                result.add(category);
            }
        }
        return result;
    }

    public Category findById(String categoryId) {
        Category category = categories.get(categoryId);
        if (category == null) {
            throw new ShopException("Category not found.");
        }
        return category;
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
        for (Category category : categories.values()) {
            if (category.getName().equalsIgnoreCase(name.trim())) {
                return true;
            }
        }
        return false;
    }
}
