package com.github.aoxter.thatwasgreat.ui.tile;

import javafx.beans.property.StringProperty;

public interface TileModel {
    StringProperty tileTextProperty();
    default boolean isAddNewTile() {
        return false;
    }
}
