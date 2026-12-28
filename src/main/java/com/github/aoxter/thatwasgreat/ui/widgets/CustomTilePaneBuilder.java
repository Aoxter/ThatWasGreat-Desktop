package com.github.aoxter.thatwasgreat.ui.widgets;

import com.github.aoxter.thatwasgreat.ui.tile.TileController;
import com.github.aoxter.thatwasgreat.ui.tile.TileModel;
import javafx.beans.InvalidationListener;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.util.Builder;

import java.util.ArrayList;
import java.util.List;

/**
 * Builder that creates tile pane for given list of elements. Elements are represented by plain text loaded from their {@link Object#toString()} implementation.
 * It supports adding new element and on click action for tiles.
 */
public class CustomTilePaneBuilder implements Builder<Pane> {
    private final static double TILE_PREF_SIZE = 230.0;
    private final static double TILES_FLOW_PANE_PREF_WRAP_LENGTH = 400.0;
    private final ObservableList<? extends TileModel> observableList;
    private final ObjectProperty<TileModel> selectedElement = new SimpleObjectProperty<>();
    private final Runnable parentTileOnClickAction;
    private final Runnable parentAddTileOnClickAction;
    private final boolean addTileEnable;
    private boolean trackingSelectedElementEnabled = false;
    private FlowPane flowPane;

    /**
     * Creates pane only with tiles for elements from list.
     * @param observableList list of elements, for each there will be created separate pane
     * @param tileOnClickAction action that will be executed when tile is clicked
     */
    public CustomTilePaneBuilder(ObservableList<? extends TileModel> observableList, Runnable tileOnClickAction) {
        this.observableList = observableList;
        this.parentTileOnClickAction = tileOnClickAction;
        this.parentAddTileOnClickAction = null;
        this.addTileEnable = false;
    }

    /**
     * Creates pane with tiles for elements from list and additional tile for adding new elements on the end.
     * @param observableList list of elements, for each there will be created separate pane
     * @param tileOnClickAction action that will be executed when tile is clicked
     * @param addTileOnClickAction action that will be executed when tile for adding new element is clicked
     */
    public CustomTilePaneBuilder(ObservableList<? extends TileModel> observableList, Runnable tileOnClickAction, Runnable addTileOnClickAction) {
        this.observableList = observableList;
        this.parentTileOnClickAction = tileOnClickAction;
        this.parentAddTileOnClickAction = addTileOnClickAction;
        this.addTileEnable = true;
    }

    /**
     * Returns created widget
     * @return created widget as Pane object
     */
    @Override
    public Pane build() {
        return createTilesPane();
    }

    /**
     * Binds unidirectionally given property to this widget selected element property. This property is changed on every click on tile.
     * If new element tile was clicked than this property indicates null value.
     * @param propertyToBind property that will be bound
     * @return this builder instance
     */
    public <T extends TileModel> CustomTilePaneBuilder bindSelectedElementProperty(ObjectProperty<T> propertyToBind) {
        propertyToBind.set((T) selectedElement.get());
        propertyToBind.addListener((obs, oldValue, newValue) ->
                selectedElement.set(newValue)
        );
        selectedElement.addListener((obs, oldValue, newValue) -> {
            @SuppressWarnings("unchecked")
            T value = (T) newValue;
            propertyToBind.set(value);
        });
        trackingSelectedElementEnabled = true;
        return this;
    }

    private Pane createTilesPane() {
        flowPane = LayoutConstructor.createStyleFlowPane("twg-categories-flow-pane");
        flowPane.setPrefWrapLength(TILES_FLOW_PANE_PREF_WRAP_LENGTH);
        flowPane.getChildren().addAll(createTiles());
        observableList.addListener((InvalidationListener) observable -> {
            flowPane.getChildren().clear();
            flowPane.getChildren().addAll(createTiles());
        });

        ScrollPane scrollPane = LayoutConstructor.createStyledScrollPane(flowPane, "twg-categories-scroll-pane");

        StackPane stackPane = LayoutConstructor.createStyledStackPane("twg-categories-stack-pane");
        stackPane.getChildren().add(scrollPane);
        return stackPane;
    }

    private Node[] createTiles() {
        List<Node> tiles = new ArrayList<>(observableList.stream().map(this::createTileForElement).toList());
        if(addTileEnable) {
            tiles.add(createAddTile());
        }
        return tiles.toArray(new Node[0]);
    }

    private Node createTileForElement(TileModel element) {
        return new TileController(element, WidgetConstructor.TileLabelSize.LARGE, this::tileOnClickAction).getView();
    }

    private void tileOnClickAction(TileModel element) {
        if(trackingSelectedElementEnabled && !element.isAddNewTile()) {
            selectedElement.set(element);
        }
        parentTileOnClickAction.run();
    }

    private Node createAddTile() {
        return new TileController(new AddTile(), WidgetConstructor.TileLabelSize.VERY_LARGE, this::addTileOnClickAction).getView();
    }

    private void addTileOnClickAction(TileModel element) {
        if(trackingSelectedElementEnabled && !element.isAddNewTile()) {
            selectedElement.set(element);
        }
        if(addTileEnable) {
            parentAddTileOnClickAction.run();
        }
    }

    private static class AddTile implements TileModel {
        private final StringProperty name = new SimpleStringProperty("+");

        @Override
        public StringProperty tileTextProperty() {
            return name;
        }

        @Override
        public boolean isAddNewTile() {
            return true;
        }
    }
}