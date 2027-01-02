package com.dannyerikson.studio;

import javafx.application.Application;

/** A plain Java entry point lets java -jar load the bundled JavaFX runtime. */
public final class StudioLauncher {

    private StudioLauncher() {}

    public static void main(String[] args) {
        Application.launch(StudioApplication.class, args);
    }
}
