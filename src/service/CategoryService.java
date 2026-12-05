package service;

import exceptions.DataStorageException;
import exceptions.EmptyInputException;
import exceptions.UnauthorizedActionException;
import interfaces.DataStore;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import model.Category;
import model.Role;
import util.IDGenerator;
import util.Session;
import util.Validator;

public class CategoryService {
    private static final String[][] DEFAULT_CATEGORIES = {
            {"Roads", "Broken roads, potholes, damaged pavements, and traffic signage."},
            {"Street Lighting", "Non-functional, flickering, or damaged streetlights."},
            {"Waste Management", "Uncollected garbage, overflowing bins, and illegal dumping."},
            {"Drainage", "Blocked drains, sewage overflow, and street waterlogging."},
            {"Water Supply", "Leaking mains, low water pressure, or contaminated supply."},
            {"Electrical", "Exposed wires, fallen poles, and public electrical hazards."},
            {"Other", "General community maintenance and public safety concerns."}
    };

    private final DataStore dataStore;
    private final ArrayList<Category> categories;
    private final HashMap<String, Category> categoriesById;

    public CategoryService(DataStore dataStore) throws DataStorageException {
        this.dataStore = dataStore;
        this.categories = new ArrayList<Category>();
        this.categoriesById = new HashMap<String, Category>();
        reload();
    }

    public final void reload() throws DataStorageException {
        ArrayList<Category> loaded = dataStore.loadCategories();
        categories.clear();
        categoriesById.clear();
        for (Category c : loaded) {
            categories.add(c);
            categoriesById.put(c.getId(), c);
        }
    }

    public void initializeDefaultCategories() throws DataStorageException {
        if (categories.isEmpty()) {
            for (String[] def : DEFAULT_CATEGORIES) {
                Category c = new Category(IDGenerator.generateCategoryId(), def[0], def[1]);
                categories.add(c);
                categoriesById.put(c.getId(), c);
            }
            dataStore.saveCategories(categories);
        }
    }

    public List<Category> getAllCategories() {
        ArrayList<Category> copy = new ArrayList<Category>(categories);
        copy.sort(Comparator.comparing(Category::getName, String.CASE_INSENSITIVE_ORDER));
        return copy;
    }

    public List<Category> getActiveCategories() {
        ArrayList<Category> active = new ArrayList<Category>();
        for (Category c : categories) {
            if (c.isActive()) {
                active.add(c);
            }
        }
        active.sort(Comparator.comparing(Category::getName, String.CASE_INSENSITIVE_ORDER));
        return active;
    }

    public Category findById(String categoryId) {
        return categoryId == null ? null : categoriesById.get(categoryId);
    }

    public String getCategoryNameById(String categoryId) {
        Category c = findById(categoryId);
        return c != null ? c.getName() : "Unknown Category";
    }

    public boolean categoryNameExists(String name, String excludeCategoryId) {
        String normalized = name.trim().toLowerCase();
        for (Category c : categories) {
            if (c.getName().trim().toLowerCase().equals(normalized)
                    && (excludeCategoryId == null || !c.getId().equals(excludeCategoryId))) {
                return true;
            }
        }
        return false;
    }

    public Category addCategory(String name, String description)
            throws UnauthorizedActionException, EmptyInputException, DataStorageException {
        Session.requireRole(Role.ADMIN);
        String validName = Validator.requireNonEmpty(name, "Category name");
        if (categoryNameExists(validName, null)) {
            throw new IllegalArgumentException("A category named '" + validName + "' already exists.");
        }
        Category category = new Category(IDGenerator.generateCategoryId(), validName, description);
        categories.add(category);
        categoriesById.put(category.getId(), category);
        dataStore.saveCategories(categories);
        return category;
    }

    public void updateCategory(String categoryId, String name, String description)
            throws UnauthorizedActionException, EmptyInputException, DataStorageException {
        Session.requireRole(Role.ADMIN);
        Category category = findById(categoryId);
        if (category == null) {
            throw new IllegalArgumentException("Category not found.");
        }
        String validName = Validator.requireNonEmpty(name, "Category name");
        if (categoryNameExists(validName, categoryId)) {
            throw new IllegalArgumentException("Another category named '" + validName + "' already exists.");
        }
        category.setName(validName);
        category.setDescription(description);
        dataStore.saveCategories(categories);
    }

    public void setCategoryActive(String categoryId, boolean active)
            throws UnauthorizedActionException, DataStorageException {
        Session.requireRole(Role.ADMIN);
        Category category = findById(categoryId);
        if (category == null) {
            throw new IllegalArgumentException("Category not found.");
        }
        category.setActive(active);
        dataStore.saveCategories(categories);
    }
}
