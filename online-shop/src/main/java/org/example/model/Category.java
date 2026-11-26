package org.example.model;

public class Category {

    private final String id;
    private String name;
    private boolean active;

    public Category(String id, String name) {
        this.id = id;
        this.name = checkName(name);
        this.active = true;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return active;
    }

    public void rename(String newName) {
        this.name = checkName(newName);
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    private static String checkName(String name) {
        if (name == null || name.isBlank()) {
            throw new ShopException("Category name cannot be empty.");
        }
        return name.trim();
    }
}
