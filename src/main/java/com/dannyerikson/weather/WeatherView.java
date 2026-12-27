package com.dannyerikson.weather;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;

// TODO: BUILD
// 	Assembles the weather screen and controls its layout.
public class WeatherView extends Div {

    public WeatherView(long profileId) {
        addClassName("moonroof-screen");

        getStyle().set("background", "#114746");

        add(new H1("Weather" + profileId));
    }
}
