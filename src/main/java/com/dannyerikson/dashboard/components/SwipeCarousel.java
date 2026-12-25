package com.dannyerikson.dashboard.components;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.dependency.JsModule;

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
}
