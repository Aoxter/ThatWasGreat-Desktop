package com.github.aoxter.thatwasgreat.ui.view;

import com.github.aoxter.thatwasgreat.ui.model.CategoryTableModel;
import com.github.aoxter.thatwasgreat.ui.model.EntryModel;
import com.github.aoxter.thatwasgreat.ui.widgets.LayoutConstructor;
import com.github.aoxter.thatwasgreat.ui.widgets.TableViewBuilder;
import com.github.aoxter.thatwasgreat.ui.widgets.WidgetConstructor;
import javafx.beans.binding.Bindings;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.util.Builder;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

public class CategoryTableViewBuilder implements Builder<Region> {
    private final CategoryTableModel model;
    private final Runnable addEntry;
    private final Runnable removeEntry;
    private final Runnable removeCategory;
    private final Runnable goBack;
    private final Region editPane;
    private TableView<EntryModel> tableView;

    public CategoryTableViewBuilder(CategoryTableModel model, Region editPane, Runnable addEntry, Runnable removeEntry, Runnable removeCategory, Runnable goBack) {
        this.model = model;
        this.addEntry = addEntry;
        this.removeEntry = removeEntry;
        this.removeCategory = removeCategory;
        this.goBack = goBack;
        this.editPane = editPane;
    }

    @Override
    public Region build() {
        BorderPane borderPane = LayoutConstructor.createMainViewBorderPane();
        borderPane.setTop(createCategoryInfo());
        borderPane.setCenter(createTable());
        borderPane.setBottom(createButtonsBar());
        return borderPane;
    }

    protected Node createCategoryInfo() {
        Pane pane = LayoutConstructor.createCategoryDetailsPane();
        pane.getChildren().add(WidgetConstructor.createCategoryNameLabel(model.nameProperty()));
        pane.getChildren().add(WidgetConstructor.createCategoryDescriptionLabel(model.descriptionProperty()));
        return pane;
    }

    protected Node createTable() {
        Pane pane = LayoutConstructor.createCategoryTablePane();
        tableView = new TableViewBuilder<>(model.entriesProperty(),false).addStringColumn("Name", "name").addByteColumn("Rating", "overallRate").bindSelectedItemProperty(model.selectedEntryProperty()).enableRowUnselectOnSecondClick().build();
        tableView.prefWidthProperty().bind(pane.widthProperty().multiply(model.tableWidthProportionProperty()));
        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldItem, newItem) -> {model.setSelectedEntryInEditMode(false);});
        pane.getChildren().add(tableView);
        pane.getChildren().add(createEntryPane(pane));
        return pane;
    }

    protected Node createEntryPane(Pane parentPane) {
        Pane entryPane = LayoutConstructor.createStyledStackPane();
        entryPane.visibleProperty().bind(model.selectedEntryProperty().isNotNull());
        entryPane.managedProperty().bind(model.selectedEntryProperty().isNotNull());
        entryPane.prefWidthProperty().bind(parentPane.widthProperty().multiply(model.entryPaneWidthProportionProperty()));
        entryPane.maxWidthProperty().bind(parentPane.widthProperty().multiply(model.entryPaneWidthProportionProperty()));

        Pane readPane = LayoutConstructor.createEntryDetailsPane();
        readPane.visibleProperty().bind(model.selectedEntryInEditModeProperty().not());
        readPane.managedProperty().bind(model.selectedEntryInEditModeProperty().not());

        Button editButton = new Button();
        editButton.setGraphic(new FontIcon(FontAwesomeSolid.PENCIL_ALT));
        editButton.setOnAction(evt -> model.setSelectedEntryInEditMode(true));

        BorderPane header = new BorderPane();
        header.setCenter(WidgetConstructor.createEntryNameLabel(Bindings.selectString(model.selectedEntryProperty(), "name")));
        header.setRight(editButton);

        readPane.getChildren().add(header);
        readPane.getChildren().add(WidgetConstructor.createRatingLabel(Bindings.selectInteger(model.selectedEntryProperty(), "overallRate")));
        readPane.getChildren().add(WidgetConstructor.createDynamicLabel(model.selectedEntryProperty().flatMap(EntryModel::descriptionProperty).orElse("")));

        Pane editPane = LayoutConstructor.createEntryDetailsPane();
        editPane.visibleProperty().bind(model.selectedEntryInEditModeProperty());
        editPane.managedProperty().bind(model.selectedEntryInEditModeProperty());

        editPane.getChildren().add(this.editPane);
        entryPane.getChildren().add(readPane);
        entryPane.getChildren().add(editPane);
        return entryPane;
    }

    protected Node createButtonsBar() {
        Pane pane = LayoutConstructor.createButtonBar();
        pane.getChildren().add(WidgetConstructor.createSaveButton("Add entry", addEntry));
        pane.getChildren().add(WidgetConstructor.createCancelButton("Remove entry", tableView.getSelectionModel().selectedItemProperty().isNull(), this::prepareAndRunRemoveEntryRunnable));
        pane.getChildren().add(WidgetConstructor.createCancelButton("Remove category", removeCategory));
        pane.getChildren().add(WidgetConstructor.createNeutralButton("Go back", goBack));
        return pane;
    }

    private void prepareAndRunRemoveEntryRunnable() {
        if(tableView.getSelectionModel().getSelectedItems() != null) {
            removeEntry.run();
            tableView.getSelectionModel().clearSelection();
        }
    }
}