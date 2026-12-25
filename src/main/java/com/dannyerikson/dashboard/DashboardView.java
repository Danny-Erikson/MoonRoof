package com.dannyerikson.dashboard;

import com.dannyerikson.dashboard.components.SwipeCarousel;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.Route;

@Route("")
public class DashboardView extends Div {

    private final Div carouselHost = new Div();

    public DashboardView() {
        setWidthFull();
        add(carouselHost);
        refreshCarousel();
        addTestButton();
    }

    private void refreshCarousel() {
        // Keep the current carousel visible until the new one is ready.
        SwipeCarousel next = CarouselFactory.create();
        carouselHost.removeAll();
        carouselHost.add(next);
    }

    // Temporary control. Later the profile menu can call refreshCarousel().
    private void addTestButton() {
        Button refresh = new Button("Refresh carousel", event -> refreshCarousel());
        refresh.getStyle()
                .set("position", "fixed")
                .set("top", "1rem")
                .set("right", "1rem")
                .set("z-index", "1")
                .set("background", "white")
                .set("color", "#16263e");
        add(refresh);
    }
}
