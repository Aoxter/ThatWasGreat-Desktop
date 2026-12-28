package com.github.aoxter.thatwasgreat.ui.tile;

import com.github.aoxter.thatwasgreat.ui.widgets.LayoutConstructor;
import com.github.aoxter.thatwasgreat.ui.widgets.WidgetConstructor;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Builder;

import java.util.function.Consumer;

public class TileBuilder implements Builder<Node> {
    private final static double TILE_PREF_SIZE = 230.0;
    private final TileModel model;
    private WidgetConstructor.TileLabelSize labelSize;
    private Consumer<TileModel> onMouseClickRunnable;

    public TileBuilder(TileModel model) {
        super();
        this.model = model;
        this.labelSize = WidgetConstructor.TileLabelSize.NORMAL;
        this.onMouseClickRunnable = null;
    }

    public TileBuilder onMouseClick(Consumer<TileModel> onMouseClickRunnable) {
        this.onMouseClickRunnable = onMouseClickRunnable;
        return this;
    }

    public TileBuilder labelSize(WidgetConstructor.TileLabelSize labelSize) {
        this.labelSize = labelSize;
        return this;
    }

    @Override
    public Node build() {
        return createTile();
    }

    private Node createTile() {
        VBox vBox = createTileLayout();
        Label label = WidgetConstructor.createDynamicStyledLabel(model.tileTextProperty(), labelSize.getStyle());
        vBox.getChildren().add(label);
        if(onMouseClickRunnable != null) {
            vBox.setOnMouseClicked(e -> {
                onMouseClickRunnable.accept(model);
            });
        }
        return vBox;
    }

    private VBox createTileLayout() {
        VBox vBox = LayoutConstructor.createStyledVBox("panel", "panel-default", "twg-tile");
        vBox.setAlignment(Pos.CENTER);
        vBox.setPrefSize(TILE_PREF_SIZE, TILE_PREF_SIZE);
        return vBox;
    }
}