package com.dannyerikson.studio;

import javafx.application.Application;
import javafx.stage.Stage;

public final class StudioApplication extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("MoonRoof Studio");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
