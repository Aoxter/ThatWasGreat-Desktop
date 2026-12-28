package com.github.aoxter.thatwasgreat.ui.view;

import com.github.aoxter.thatwasgreat.ui.model.EditEntryModel;
import com.github.aoxter.thatwasgreat.ui.widgets.EditableEntryFormBuilder;
import com.github.aoxter.thatwasgreat.ui.widgets.LayoutConstructor;
import com.github.aoxter.thatwasgreat.ui.widgets.WidgetConstructor;
import javafx.scene.Node;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.util.Builder;

public class EditEntryViewBuilder implements Builder<Region> {
    private final EditEntryModel model;
    private final Runnable saveEntry;
    private final Runnable cancel;

    public EditEntryViewBuilder(EditEntryModel model, Runnable saveEntry, Runnable cancel) {
        this.model = model;
        this.saveEntry = saveEntry;
        this.cancel = cancel;
    }

    @Override
    public Region build() {
        BorderPane borderPane = LayoutConstructor.createMainViewBorderPane();
        borderPane.setCenter(createForm());
        borderPane.setBottom(createButtonsBar());
        return borderPane;
    }

    protected Node createForm() {
        return new EditableEntryFormBuilder(model.nameProperty(), model.showNameErrorProperty(), model.nameErrorMessageProperty(), model.overallRateProperty(), model.descriptionProperty()).build();
    }

    protected Node createButtonsBar() {
        Pane pane = LayoutConstructor.createButtonBar();
        pane.getChildren().add(WidgetConstructor.createSaveButton("Save", model.modelIsValidProperty().not(), saveEntry));
        pane.getChildren().add(WidgetConstructor.createCancelButton("Cancel", cancel));
        return pane;
    }
}