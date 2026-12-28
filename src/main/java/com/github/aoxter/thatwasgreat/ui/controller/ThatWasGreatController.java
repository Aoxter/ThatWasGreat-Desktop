package com.github.aoxter.thatwasgreat.ui.controller;

import com.github.aoxter.thatwasgreat.ui.model.ThatWasGreatModel;
import com.github.aoxter.thatwasgreat.ui.model.View;
import com.github.aoxter.thatwasgreat.ui.model.ViewModel;
import com.github.aoxter.thatwasgreat.ui.view.ThatWasGreatViewBuilder;
import javafx.application.Platform;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import javafx.util.Builder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class ThatWasGreatController extends MVCController {
    @Autowired
    Environment environment;
    @Autowired
    CategoriesController categoriesController;
    @Autowired
    SettingsController settingsController;
    @Autowired
    ErrorController errorController;

    private final ThatWasGreatModel model;
    private final Stage primaryStage;

    public ThatWasGreatController(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.model = ThatWasGreatModel.getInstance();
    }

    public Region buildView() {
        initModel();
        registerView(new ViewModel(View.CATEGORIES, categoriesController.buildView(this::registerView)));
        registerView(new ViewModel(View.SETTINGS, settingsController.buildView()));
        registerView(new ViewModel(View.ERROR, errorController.buildView(model.errorMessageProperty())));
        Builder<Region> viewBuilder = new ThatWasGreatViewBuilder(model, this::switchNavigationMenuVisibility).windowControlHandlers(this::switchMinimized, this::switchMaximized, this::stop);
        Region region = viewBuilder.build();
        region.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/styles/main.css")).toExternalForm());
        this.model.currentViewProperty().setValue(View.CATEGORIES);
        return region;
    }

    private void initModel() {
        primaryStage.maximizedProperty().addListener((obs, oldVal, maximized) -> {
            model.setWindowMaximizedButtonText(maximized ? "❐" : "☐");
        });
        model.setAppTitle(Objects.requireNonNull(environment.getProperty("application.title")));
        model.setAppWindowWidth(Integer.parseInt(Objects.requireNonNull(environment.getProperty("application.window.width"))));
        model.setAppWindowHeight(Integer.parseInt(Objects.requireNonNull(environment.getProperty("application.window.height"))));
        model.currentViewProperty().addListener((ob, oldValue, newValue) -> changeView(oldValue, newValue));
    }

    private void changeView(View oldView, View newView) {
        if(oldView != null) {
            model.getAllRegisteredViews().get(oldView).visibleProperty().set(false);
        }
        model.getAllRegisteredViews().get(newView).visibleProperty().set(true);
    }

    public void switchNavigationMenuVisibility() {
        model.setNavigationMenuShown(!model.isNavigationMenuShown());
    }

    public void stop() {
        primaryStage.close();
        Platform.exit();
    }

    public void switchMinimized() {
        primaryStage.setIconified(true);
    }

    public void switchMaximized() {
        primaryStage.setMaximized(!primaryStage.isMaximized());
    }

    public void registerView(ViewModel viewModel) {
        model.getAllRegisteredViews().put(viewModel.getView(), viewModel);
    }
}
