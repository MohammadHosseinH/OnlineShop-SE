package org.example.model;

import java.util.UUID;

/**
 * A product category. Only active categories are shown to customers.
 */
public class Category {

    private final String id = UUID.randomUUID().toString();
    private String name;
    private boolean active = true;

    public Category(String name) {
        this.name = Validations.requireNotBlank(name, "category name");
    }

    public void rename(String newName) {
        this.name = Validations.requireNotBlank(newName, "category name");
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean isActive() {
        return active;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
