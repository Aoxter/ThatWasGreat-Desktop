package com.github.aoxter.thatwasgreat.ui.controller;

import com.github.aoxter.thatwasgreat.core.dto.CategoryWithEntriesDTO;
import com.github.aoxter.thatwasgreat.core.dto.EntryDTO;
import com.github.aoxter.thatwasgreat.ui.model.EditEntryModel;
import com.github.aoxter.thatwasgreat.ui.model.EntryModel;
import com.github.aoxter.thatwasgreat.ui.view.EditEntryViewBuilder;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.layout.Region;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class EditEntryController extends MVCController {
    private EditEntryModel model;
    private final ObjectProperty<CategoryWithEntriesDTO> categoryModel = new SimpleObjectProperty<>();
    private Runnable parentSaveRunnable = null;
    private Runnable parentCancelRunnable = null;
    private final Logger logger = LoggerFactory.getLogger(EditEntryController.class);

    public Region buildView(final ObjectProperty<CategoryWithEntriesDTO> categoryModel, final ObjectProperty<EntryModel> originalEntryModel, Runnable saveRunnable, Runnable cancelRunnable) {
        this.parentSaveRunnable = saveRunnable;
        this.parentCancelRunnable = cancelRunnable;
        this.categoryModel.bindBidirectional(categoryModel);
        initModel();
        this.model.originalEntryModelProperty().bindBidirectional(originalEntryModel);
        return new EditEntryViewBuilder(model, this::saveEntry, this::cancel).build();
    }

    private void initModel() {
        this.model = new EditEntryModel();
        this.model.showNameErrorProperty().bind(Bindings.createBooleanBinding(this::isNameIncorrect, model.nameProperty()));
        this.model.modelIsValidProperty().bind(Bindings.createBooleanBinding(this::isFormValid, model.nameProperty(), model.overallRateProperty()));
        this.model.originalEntryModelProperty().addListener((obs, oldEntry, newEntry) -> updateNewEntryModel(newEntry));
        this.categoryModel.addListener((ob, oldValue, newValue) -> updateCategoryModel(newValue));
    }

    private void updateCategoryModel(CategoryWithEntriesDTO categoryModel) {
        if(categoryModel != null) {
            this.model.setNamesAlreadyUsed(categoryModel.getEntries().stream().map(EntryDTO::getName).toList());
        }
        else {
            this.model.setNamesAlreadyUsed(new ArrayList<>());
        }
    }

    private void updateNewEntryModel(EntryModel newEntryModel) {
        if (newEntryModel != null) {
            model.setName(newEntryModel.getName());
            model.setDescription(newEntryModel.getDescription());
            model.setOverallRate(newEntryModel.getOverallRate());
        } else {
            model.setName("");
            model.setDescription("");
        }
    }

    private void saveEntry() {
        if(model.getOriginalEntryModel() != null) {
            model.getOriginalEntryModel().setName(model.getName());
            model.getOriginalEntryModel().setDescription(model.getDescription());
            model.getOriginalEntryModel().setOverallRate(model.getOverallRate());
        }
        parentSaveRunnable.run();
    }

    private void cancel() {
        updateNewEntryModel(model.getOriginalEntryModel());
        parentCancelRunnable.run();
    }

    private boolean isNameIncorrect() {
        boolean nameDuplicated = model.getNamesAlreadyUsed().contains(model.getName()) && !(model.getOriginalEntryModel() != null && model.getName().equals(model.getOriginalEntryModel().getName()));
        model.setNameErrorMessage(nameDuplicated ? "Entry with such name already exists." : "");
        return nameDuplicated;
    }

    private boolean isFormValid() {
        return model.getName() != null && !model.getName().isEmpty() && (!model.getNamesAlreadyUsed().contains(model.getName()) || (model.getOriginalEntryModel() != null && model.getName().equals(model.getOriginalEntryModel().getName()))) && model.getOverallRate() != null;
    }
}

