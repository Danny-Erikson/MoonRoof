package com.dannyerikson.views;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;

public class FinanceView extends Div {

    public FinanceView(long profileId) {
        addClassName("moonroof-screen");

        getStyle().set("background", "#582f39");

        add(new H1("Finance" + profileId));
    }
}
