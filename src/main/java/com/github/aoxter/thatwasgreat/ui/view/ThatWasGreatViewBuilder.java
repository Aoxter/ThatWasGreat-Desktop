package com.github.aoxter.thatwasgreat.ui.view;

import com.github.aoxter.thatwasgreat.ui.model.ThatWasGreatModel;
import com.github.aoxter.thatwasgreat.ui.model.View;
import com.github.aoxter.thatwasgreat.ui.model.ViewModel;
import com.github.aoxter.thatwasgreat.ui.widgets.LayoutConstructor;
import com.github.aoxter.thatwasgreat.ui.widgets.WidgetConstructor;
import javafx.beans.property.StringProperty;
import javafx.scene.Node;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Builder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.stream.Collectors;

public class ThatWasGreatViewBuilder implements Builder<Region> {
    private final BorderPane mainLayoutBorderPane = new BorderPane();
    private final ThatWasGreatModel model;
    private final Runnable switchNavigationMenuVisibility;
    private Runnable minimizeWindowRunnable;
    private Runnable maximizeWindowRunnable;
    private Runnable closeWindowRunnable;
    private final Logger logger = LoggerFactory.getLogger(ThatWasGreatViewBuilder.class);

    public ThatWasGreatViewBuilder(final ThatWasGreatModel model, Runnable switchNavigationMenuVisibility) {
        this.model = model;
        this.switchNavigationMenuVisibility = switchNavigationMenuVisibility;
    }

    public ThatWasGreatViewBuilder windowControlHandlers(Runnable minimizeWindowRunnable, Runnable maximizeWindowRunnable, Runnable closeWindowRunnable) {
        this.minimizeWindowRunnable = minimizeWindowRunnable;
        this.maximizeWindowRunnable = maximizeWindowRunnable;
        this.closeWindowRunnable = closeWindowRunnable;
        return this;
    }

    @Override
    public Region build() {
        mainLayoutBorderPane.setPrefWidth(model.getAppWindowWidth());
        mainLayoutBorderPane.setPrefHeight(model.getAppWindowHeight());
        mainLayoutBorderPane.setTop(createTopPanel());
        mainLayoutBorderPane.setLeft(createNavigationMenu());
        mainLayoutBorderPane.setCenter(createCentre());
        return mainLayoutBorderPane;
    }

    private Node createTopPanel() {
        Pane topPane = LayoutConstructor.createTopPane();
        topPane.getChildren().add(createNavMenuVisibilityButton(switchNavigationMenuVisibility));
        topPane.getChildren().add(createAppTitleLabel(model.appTitleProperty()));
        topPane.getChildren().add(createMinimizeButton(minimizeWindowRunnable));
        topPane.getChildren().add(createMaximizeButton(maximizeWindowRunnable));
        topPane.getChildren().add(createCloseButton(closeWindowRunnable));
        return topPane;
    }

    private Node createNavMenuVisibilityButton(Runnable toggleNavigationMenu) {
        return WidgetConstructor.createMainMenuButton("☰", toggleNavigationMenu);
    }

    private Node createAppTitleLabel(StringProperty stringProperty) {
        return WidgetConstructor.createAppTitleLabel(stringProperty);
    }

    private Node createMinimizeButton(Runnable minimizeWindow) {
        return WidgetConstructor.createMainMenuButton("—", minimizeWindow);
    }

    private Node createMaximizeButton(Runnable maximizeWindow) {
        return WidgetConstructor.createDynamicMainMenuButton(model.windowMaximizedButtonTextProperty(), maximizeWindow);
    }

    private Node createCloseButton(Runnable closeWindow) {
        return WidgetConstructor.createMainMenuButton("✕", closeWindow);
    }

    private Node createNavigationMenu() {
        Pane navigationPane = LayoutConstructor.createNavigationPane();
        navigationPane.visibleProperty().bind(model.navigationMenuShownProperty());
        navigationPane.managedProperty().bind(model.navigationMenuShownProperty());
        navigationPane.getChildren().add(createOpenCategoriesButton(() -> model.setCurrentView(View.CATEGORIES)));
        navigationPane.getChildren().add(createOpenSettingsButton(() -> model.setCurrentView(View.SETTINGS)));
        return navigationPane;
    }

    private Node createOpenCategoriesButton(Runnable onAction) {
        return WidgetConstructor.createMainMenuButton("Categories", onAction);
    }

    private Node createOpenSettingsButton(Runnable onAction) {
        return WidgetConstructor.createMainMenuButton("Settings", onAction);
    }


    private Region createCentre() {
        StackPane stackPane = new StackPane();
        stackPane.getChildren().addAll(model.getAllRegisteredViews().values().stream().map(ViewModel::getRegion).collect(Collectors.toList()));
        return stackPane;
    }
}
