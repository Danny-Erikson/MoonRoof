package com.dannyerikson.dashboard.components;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.function.SerializableRunnable;
import com.vaadin.flow.shared.Registration;

@Tag("swipe-carousel")
@JsModule("./swipe-carousel.js")
@CssImport("./swipe-carousel.css")
public class SwipeCarousel extends Component implements HasComponents {

    public SwipeCarousel() {
        getElement().setAttribute("role", "region");
        getElement().setAttribute("aria-roledescription", "carousel");
        getElement().setAttribute("aria-label", "MoonRoof screens");
        getElement().setAttribute("tabindex", "0");
    }

    // The web component fires this after a pull down from the top edge, on any screen.
    public Registration onPullDown(SerializableRunnable handler) {
        return getElement().addEventListener("moonroof-pull-down", event -> handler.run());
    }
}
