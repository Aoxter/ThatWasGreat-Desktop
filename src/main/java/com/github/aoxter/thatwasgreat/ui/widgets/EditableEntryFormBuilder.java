package com.github.aoxter.thatwasgreat.ui.widgets;

import com.github.aoxter.thatwasgreat.core.config.Consts;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.layout.Pane;

public final class EditableEntryFormBuilder extends FormBuilder {
    private final StringProperty nameProperty;
    private final BooleanProperty showNameErrorProperty;
    private final StringProperty nameErrorMessageProperty;
    private final IntegerProperty overallRateProperty;
    private final StringProperty descriptionProperty;


    public EditableEntryFormBuilder(StringProperty nameProperty, BooleanProperty showNameErrorProperty, StringProperty nameErrorMessageProperty, IntegerProperty overallRateProperty, StringProperty descriptionProperty) {
        //TODO assign as now or maybe bind?
        this.nameProperty = nameProperty;
        this.showNameErrorProperty = showNameErrorProperty;
        this.nameErrorMessageProperty = nameErrorMessageProperty;
        this.overallRateProperty = overallRateProperty;
        this.descriptionProperty = descriptionProperty;
        super();
    }

    @Override
    public Pane build() {
        addPositionWithValidation("Name", WidgetConstructor.createBoundTextField(nameProperty), showNameErrorProperty, nameErrorMessageProperty);
        addPosition("Rating", WidgetConstructor.createHorizontalToggleGroup(Consts.ONE_TO_TEN_RATING_FORM_VALUES, overallRateProperty));
        addPosition("Description (optional)", WidgetConstructor.createBoundTextArea(descriptionProperty));
        return super.build();
    }
}
