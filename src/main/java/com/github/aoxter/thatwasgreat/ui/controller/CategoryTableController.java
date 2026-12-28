package com.github.aoxter.thatwasgreat.ui.controller;

import com.github.aoxter.thatwasgreat.core.dto.CategoryWithEntriesDTO;
import com.github.aoxter.thatwasgreat.core.dto.EntryDTO;
import com.github.aoxter.thatwasgreat.core.service.CategoryService;
import com.github.aoxter.thatwasgreat.ui.model.CategoryTableModel;
import com.github.aoxter.thatwasgreat.ui.model.EntryModel;
import com.github.aoxter.thatwasgreat.ui.model.View;
import com.github.aoxter.thatwasgreat.ui.model.ViewModel;
import com.github.aoxter.thatwasgreat.ui.view.CategoryTableViewBuilder;
import com.github.aoxter.thatwasgreat.ui.widgets.AlertConstructor;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.Region;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Component
public class CategoryTableController extends MVCController {
    @Autowired
    private CategoryService categoryService;
    @Autowired
    NewEntryController newEntryController;
    @Autowired
    EditEntryController editEntryController;
    ObjectProperty<CategoryWithEntriesDTO> categoryModel = new SimpleObjectProperty<>();
    private CategoryTableModel model;
    private Runnable removeCategoryRunnable;
    private final Logger logger = LoggerFactory.getLogger(CategoryTableController.class);

    public Region buildView(final ObjectProperty<CategoryWithEntriesDTO> categoryModel, Consumer<ViewModel> registerView, Runnable removeCategoryRunnable) {
        initModel();
        this.removeCategoryRunnable = removeCategoryRunnable;
        this.categoryModel.bindBidirectional(categoryModel);
        this.categoryModel.addListener((ob, oldValue, newValue) -> reloadData(newValue));
        Region entryEditPane = editEntryController.buildView(this.categoryModel, model.selectedEntryProperty(), this::saveEditedEntry, this::cancelEntryEdit);
        registerView.accept(new ViewModel(View.NEW_ENTRY, newEntryController.buildView(this.categoryModel, this::saveNewEntry)));
        return new CategoryTableViewBuilder(model, entryEditPane, this::addEntry, this::removeEntry, this::removeCategory, this::goBack).build();
    }

    private void initModel() {
        model = new CategoryTableModel();
        model.tableWidthProportionProperty().bind(
                Bindings.createDoubleBinding(
                        () -> model.selectedEntryProperty().get() == null ? 1.0 : 0.7,
                        model.selectedEntryProperty()
                )
        );
        model.setEntryPaneWidthProportion(0.3);
    }

    private void reloadData(CategoryWithEntriesDTO newCategory) {
        if(newCategory != null) {
            model.setId(newCategory.getId());
            model.setName(newCategory.getName());
            model.setDescription(newCategory.getDescription());
            model.setRatingForm(newCategory.getRatingForm());
            model.setEntries(newCategory.getEntries().stream().map(this::castEntryDTOToEntryModel).collect(Collectors.toList()));
        }
        else {
        }
    }

    private void removeCategory() {
        if(ButtonType.OK.equals(AlertConstructor.showConfirmationAlert("Are you sure?", "This action will remove this category and all of its entries. It cannot be undone."))) {
            try {
                categoryService.delete(model.getId());
                removeCategoryRunnable.run();
                goBack();
            } catch (Exception e) {
                logger.error("Unable to remove category from database: {}", e.getMessage());
                AlertConstructor.showErrorAlert("Database error", "Unable to remove category from database.");
            }
        }
    }

    private void goBack() {
        changeView(View.CATEGORIES);
    }

    private void addEntry() {
        changeView(View.NEW_ENTRY);
    }

    private void saveNewEntry(EntryDTO entry) {
        model.getEntries().add(castEntryDTOToEntryModel(entry));
        categoryModel.set(categoryService.updateAndReturn(castModelToCategoryWithEntriesDTO()));
    }

    private void removeEntry() {
        if(ButtonType.OK.equals(AlertConstructor.showConfirmationAlert("Are you sure?", "This action will remove currently selected entry. It cannot be undone."))) {
            List<EntryModel> entriesBackup = model.getEntries().stream().toList();
            try {
                model.getEntries().remove(model.getSelectedEntry());
                categoryModel.set(categoryService.updateAndReturn(castModelToCategoryWithEntriesDTO()));
            } catch (Exception e) {
                model.setEntries(entriesBackup);
                logger.error("Unable to remove entry from database: {}", e.getMessage());
                AlertConstructor.showErrorAlert("Database Error", "Unable to remove these entries from database");
            }
        }
    }

    private void cancelEntryEdit() {
        model.setSelectedEntryInEditMode(false);
    }

    private void saveEditedEntry() {
        try {
            categoryService.update(castModelToCategoryWithEntriesDTO());
        } catch (Exception e) {
            logger.error("Unable to save changes to database: {}", e.getMessage());
            AlertConstructor.showErrorAlert("Database error", "Unable to save changes to database.");
        }

        model.setSelectedEntryInEditMode(false);
    }

    private CategoryWithEntriesDTO castModelToCategoryWithEntriesDTO() {
        CategoryWithEntriesDTO categoryToUpdate = new CategoryWithEntriesDTO(model.getId());
        categoryToUpdate.setName(model.getName());
        categoryToUpdate.setDescription(model.getDescription());
        categoryToUpdate.setRatingForm(model.getRatingForm());
        categoryToUpdate.setEntries(model.getEntries().stream().map(this::castEntryModelToEntryDTOModel).collect(Collectors.toSet()));
        return categoryToUpdate;
    }

    private EntryModel castEntryDTOToEntryModel(final EntryDTO entryDTO) {
        EntryModel entryModel = new EntryModel();
        if(entryDTO.getId() != null) {
            entryModel.setId(entryDTO.getId());
        }
        entryModel.setName(entryDTO.getName());
        entryModel.setDescription(entryDTO.getDescription());
        entryModel.setOverallRate((int) entryDTO.getOverallRate());
        return entryModel;
    }

    private EntryDTO castEntryModelToEntryDTOModel(final EntryModel entryModel) {
        EntryDTO entryDTO = new EntryDTO(entryModel.getId());
        entryDTO.setName(entryModel.getName());
        entryDTO.setDescription(entryModel.getDescription());
        entryDTO.setOverallRate((byte) entryModel.getOverallRate().intValue());
        return entryDTO;
    }


}
