package com.github.aoxter.thatwasgreat.ui.model;

import com.github.aoxter.thatwasgreat.core.dto.CategoryWithEntriesDTO;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;

public class CategoriesModel {
    private final ObservableList<CategoryModel> categories = FXCollections.observableArrayList();
    private final ObjectProperty<CategoryModel> selectedCategory = new SimpleObjectProperty<>();
    private final ObjectProperty<CategoryWithEntriesDTO> selectedCategoryWithEntries = new SimpleObjectProperty<>();

    public ObservableList<CategoryModel> getCategories() {
        return categories;
    }

    public void setCategories(List<CategoryModel> categories) {
        this.categories.setAll(categories);
    }

    public CategoryModel getSelectedCategory() {
        return selectedCategory.get();
    }

    public ObjectProperty<CategoryModel> selectedCategoryProperty() {
        return selectedCategory;
    }

    public void setSelectedCategory(CategoryModel category) {
        selectedCategory.set(category);
    }

    public ObjectProperty<CategoryWithEntriesDTO> selectedCategoryWithEntriesProperty() {
        return selectedCategoryWithEntries;
    }

    public void setSelectedCategoryWithEntries(CategoryWithEntriesDTO category) {
        selectedCategoryWithEntries.set(category);
    }
}
