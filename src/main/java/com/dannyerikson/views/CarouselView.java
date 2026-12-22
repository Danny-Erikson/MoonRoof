package com.dannyerikson.views;

import com.dannyerikson.components.SwipeCarousel;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.Route;

@Route("")
public class CarouselView extends Div {

    public CarouselView() {
        setWidthFull();

        SwipeCarousel carousel = new SwipeCarousel();

        carousel.add(
                new HomeView(),
                new WeatherView(),
                new CalendarView(),
                new FinanceView()
        );

        add(carousel);
    }
}
