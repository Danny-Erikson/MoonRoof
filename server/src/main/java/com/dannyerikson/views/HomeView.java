package com.dannyerikson.views;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;

public class HomeView extends Div {

    public HomeView(long profileId) {
        addClassName("moonroof-screen");

        getStyle().set("background", "#16263e");

        add(new H1("Home" + profileId));
    }
}
