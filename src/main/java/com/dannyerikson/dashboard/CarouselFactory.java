package com.dannyerikson.dashboard;

import com.dannyerikson.dashboard.components.SwipeCarousel;
import com.dannyerikson.views.CalendarView;
import com.dannyerikson.views.FinanceView;
import com.dannyerikson.views.HomeView;
import com.dannyerikson.weather.WeatherView;

public final class CarouselFactory {

    private CarouselFactory() {
    }

    public static SwipeCarousel create() {
        SwipeCarousel carousel = new SwipeCarousel();

        // Each call builds fresh screens in swipe order, starting on Home.
        carousel.add(
                new HomeView(),
                new WeatherView(),
                new CalendarView(),
                new FinanceView()
        );

        return carousel;
    }
}
