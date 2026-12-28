package com.github.aoxter.thatwasgreat.ui.model;

import com.github.aoxter.thatwasgreat.core.model.RatingForm;
import com.github.aoxter.thatwasgreat.ui.tile.TileModel;
import javafx.beans.property.*;

public class CategoryModel implements TileModel {
    private final LongProperty id = new SimpleLongProperty();
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty description = new SimpleStringProperty();
    private final ObjectProperty<RatingForm> ratingForm = new SimpleObjectProperty<>();

    public Long getId() {
        return id.get();
    }

    public LongProperty idProperty() {
        return id;
    }

    public void setId(Long id) {
        this.id.set(id);
    }

    public String getName() {
        return name.get();
    }

    public StringProperty nameProperty() {
        return name;
    }

    public void setName(String name) {
        this.name.set(name);
    }

    public String getDescription() {
        return description.get();
    }

    public StringProperty descriptionProperty() {
        return description;
    }

    public void setDescription(String description) {
        this.description.set(description);
    }

    public RatingForm getRatingForm() {
        return ratingForm.get();
    }

    public ObjectProperty<RatingForm> ratingFormProperty() {
        return ratingForm;
    }

    public void setRatingForm(RatingForm ratingForm) {
        this.ratingForm.set(ratingForm);
    }

    @Override
    public StringProperty tileTextProperty() {
        return nameProperty();
    }
}
