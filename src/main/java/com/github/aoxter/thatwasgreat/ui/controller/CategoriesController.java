package com.github.aoxter.thatwasgreat.ui.controller;

import com.github.aoxter.thatwasgreat.core.dto.CategoryDTO;
import com.github.aoxter.thatwasgreat.core.dto.NewCategoryDTO;
import com.github.aoxter.thatwasgreat.core.service.CategoryService;
import com.github.aoxter.thatwasgreat.ui.model.CategoriesModel;
import com.github.aoxter.thatwasgreat.ui.model.CategoryModel;
import com.github.aoxter.thatwasgreat.ui.model.View;
import com.github.aoxter.thatwasgreat.ui.model.ViewModel;
import com.github.aoxter.thatwasgreat.ui.view.CategoriesViewBuilder;
import com.github.aoxter.thatwasgreat.ui.widgets.AlertConstructor;
import javafx.scene.layout.Region;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;
import java.util.stream.Collectors;

@Component
public class CategoriesController extends MVCController {
    @Autowired
    NewCategoryController newCategoryController;
    @Autowired
    CategoryTableController categoryTableController;
    @Autowired
    private CategoryService categoryService;
    private final Logger logger = LoggerFactory.getLogger(CategoriesController.class);
    private final CategoriesModel model = new CategoriesModel();

    public Region buildView(Consumer<ViewModel> registerView) {
        initModel();
        registerView.accept(new ViewModel(View.NEW_CATEGORY, newCategoryController.buildView(this::saveNewCategory)));
        registerView.accept(new ViewModel(View.CATEGORY_TABLE, categoryTableController.buildView(model.selectedCategoryWithEntriesProperty(), registerView, this::removeCategory)));
        return new CategoriesViewBuilder(model, this::showNewCategoryView, this::showCategoryView).build();
    }

    protected void initModel() {
        model.setCategories(categoryService.getAll().stream().map(this::castCategoryDTOToCategoryModel).collect(Collectors.toList()));
        model.selectedCategoryProperty().addListener((ob, oldValue, newValue) -> loadSelectedCategoryWithEntries(newValue));
    }

    private void loadSelectedCategoryWithEntries(CategoryModel categoryModel) {
        if(categoryModel != null) {
            model.setSelectedCategoryWithEntries(categoryService.getWithEntries(categoryModel.getId()));
        }
        else {
            model.setSelectedCategoryWithEntries(null);
        }
    }

    private void saveNewCategory(NewCategoryDTO category) {
        if(categoryService.getAllNames().contains(category.getName())) {
            AlertConstructor.showWarningAlert("Incorrect data", "Category with such name already exists.");
        }
        CategoryDTO createdCategory = categoryService.createAndReturn(category);
        model.getCategories().add(castCategoryDTOToCategoryModel(createdCategory));
    }

    private void showNewCategoryView() {
        changeView(View.NEW_CATEGORY);
    }

    private void showCategoryView() {
        if(model.getSelectedCategory() != null) {
            switch (model.getSelectedCategory().getRatingForm()) {
                case OneToTen -> changeView(View.CATEGORY_TABLE);
                case STARS -> changeView(View.CATEGORY_STARS);
                case TIER -> changeView(View.CATEGORY_TIERS);
            }
        }
    }

    private void removeCategory() {
        model.getCategories().remove(model.getSelectedCategory());
        model.setSelectedCategory(null);
    }

    private CategoryModel castCategoryDTOToCategoryModel(CategoryDTO categoryDTO) {
        CategoryModel categoryModel = new CategoryModel();
        categoryModel.setId(categoryDTO.getId());
        categoryModel.setName(categoryDTO.getName());
        categoryModel.setDescription(categoryDTO.getDescription());
        categoryModel.setRatingForm(categoryDTO.getRatingForm());
        return categoryModel;
    }

}
