package com.dannyerikson.views;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;

public class CalendarView extends Div {

    public CalendarView(long profileId) {
        addClassName("moonroof-screen");

        getStyle().set("background", "#392951");

        add(new H1("Calendar" + profileId));
    }
}
