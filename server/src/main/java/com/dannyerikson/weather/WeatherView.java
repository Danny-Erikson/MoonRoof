package com.dannyerikson.weather;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;

// TODO: BUILD
// 	Assembles the weather screen and controls its layout.
public class WeatherView extends Div {

    public WeatherView(long profileId) {
        addClassName("moonroof-screen");

        getStyle().set("background", "#121212");

        Image weatherIcon = new Image(
                "images/weather/codes/0-clear-day.svg",
                "Sunny"
        );

        weatherIcon.setWidth("200px");
        weatherIcon.setHeight("200px");

        add(new H1("Weather " + profileId), weatherIcon);
    }
}
