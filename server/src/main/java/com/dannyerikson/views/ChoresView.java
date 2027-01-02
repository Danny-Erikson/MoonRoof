package com.dannyerikson.views;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;

public class ChoresView extends Div {

    public ChoresView(long profileId) {
        addClassName("moonroof-screen");

        getStyle().set("background", "#185d06");

        add(new H1("Chores" + profileId));
    }
}
