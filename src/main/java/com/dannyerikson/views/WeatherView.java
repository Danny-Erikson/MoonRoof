package com.dannyerikson.views;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;

public class WeatherView extends Div {

    public WeatherView() {
        addClassName("moonroof-screen");

        getStyle().set("background", "#114746");

        add(new H1("Weather"));
    }
}
