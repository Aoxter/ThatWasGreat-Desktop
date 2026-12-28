package com.github.aoxter.thatwasgreat.ui.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.layout.Region;

public class ViewModel {
    private final View view;
    private final Region region;
    private final BooleanProperty visible = new SimpleBooleanProperty(false);

    public ViewModel(View view, Region region) {
        this.view = view;
        this.region = region;
        this.region.visibleProperty().bind(visible);
    }

    public View getView() {
        return view;
    }

    public Region getRegion() {
        return region;
    }

    public boolean isVisible() {
        return visible.get();
    }

    public BooleanProperty visibleProperty() {
        return visible;
    }
}
