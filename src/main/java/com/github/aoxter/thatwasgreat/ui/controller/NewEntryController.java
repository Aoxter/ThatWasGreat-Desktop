package com.github.aoxter.thatwasgreat.ui.controller;

import com.github.aoxter.thatwasgreat.core.dto.CategoryWithEntriesDTO;
import com.github.aoxter.thatwasgreat.core.dto.EntryDTO;
import com.github.aoxter.thatwasgreat.ui.model.NewEntryModel;
import com.github.aoxter.thatwasgreat.ui.model.View;
import com.github.aoxter.thatwasgreat.ui.view.NewEntryViewBuilder;
import com.github.aoxter.thatwasgreat.ui.widgets.AlertConstructor;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.layout.Region;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.function.Consumer;

@Component
public class NewEntryController extends MVCController {
    private NewEntryModel model;
    private final ObjectProperty<CategoryWithEntriesDTO> categoryModel = new SimpleObjectProperty<>();
    private Consumer<EntryDTO> parentSaveEntry = null;
    private final Logger logger = LoggerFactory.getLogger(NewEntryController.class);

    public Region buildView(final ObjectProperty<CategoryWithEntriesDTO> categoryModel, Consumer<EntryDTO> parentSaveEntry) {
        this.parentSaveEntry = parentSaveEntry;
        this.categoryModel.bindBidirectional(categoryModel);
        initModel();
        return new NewEntryViewBuilder(model, this::saveEntry, this::goBack).build();
    }

    private void initModel() {
        this.model = new NewEntryModel();
        this.model.showNameErrorProperty().bind(Bindings.createBooleanBinding(this::isNameIncorrect, model.nameProperty()));
        this.model.modelIsValidProperty().bind(Bindings.createBooleanBinding(this::isFormValid, model.nameProperty(), model.overallRateProperty()));
        this.categoryModel.addListener((ob, oldValue, newValue) -> updateCategoryModel(newValue));
    }

    private void clearData() {
        model.setName(null);
        model.setDescription(null);
        model.setOverallRate(0);
    }

    private void updateCategoryModel(CategoryWithEntriesDTO categoryModel) {
        if(categoryModel != null) {
            this.model.setNamesAlreadyUsed(categoryModel.getEntries().stream().map(EntryDTO::getName).toList());
        }
        else {
            this.model.setNamesAlreadyUsed(new ArrayList<>());
        }
    }

    private void saveEntry() {
        EntryDTO entry = new EntryDTO();
        entry.setName(model.getName());
        entry.setDescription(model.getDescription());
        entry.setOverallRate((byte)model.getOverallRate().intValue());
        try {
            parentSaveEntry.accept(entry);
            goBack();
        } catch (Exception e) {
            logger.error("Unable to save entry to database: {}", e.getMessage());
            AlertConstructor.showErrorAlert("Database error", "Unable to save this entry to database.");
        }
    }

    private void goBack() {
        clearData();
        switch (categoryModel.get().getRatingForm()) {
            case OneToTen -> changeView(View.CATEGORY_TABLE);
        }
    }

    private boolean isNameIncorrect() {
        boolean nameDuplicated = model.getNamesAlreadyUsed().contains(model.getName());
        model.setNameErrorMessage(nameDuplicated ? "Entry with such name already exists." : "");
        return nameDuplicated;
    }

    private boolean isFormValid() {
        return model.getName() != null && !model.getName().isEmpty() && !model.getNamesAlreadyUsed().contains(model.getName()) && model.getOverallRate() != null;
    }

}
