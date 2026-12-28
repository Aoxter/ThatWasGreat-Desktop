package com.github.aoxter.thatwasgreat.ui.tile;

import com.github.aoxter.thatwasgreat.ui.widgets.WidgetConstructor;
import javafx.scene.Node;

import java.util.function.Consumer;

public class TileController {
    TileBuilder tileBuilder;

    public TileController(TileModel tileModel) {
        this.tileBuilder = new TileBuilder(tileModel);
    }

    public TileController(TileModel tileModel, WidgetConstructor.TileLabelSize labelSize) {
        this.tileBuilder = new TileBuilder(tileModel).labelSize(labelSize);
    }

    public TileController(TileModel tileModel, Consumer<TileModel> onMouseClickRunnable) {
        this.tileBuilder = new TileBuilder(tileModel).onMouseClick(onMouseClickRunnable);
    }

    public TileController(TileModel tileModel, WidgetConstructor.TileLabelSize labelSize, Consumer<TileModel> onMouseClickRunnable) {
        this.tileBuilder = new TileBuilder(tileModel).labelSize(labelSize).onMouseClick(onMouseClickRunnable);
    }

    public Node getView() {
        return tileBuilder.build();
    }
}
