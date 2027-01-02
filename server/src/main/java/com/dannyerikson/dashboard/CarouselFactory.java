package com.dannyerikson.dashboard;

import com.dannyerikson.core.profile.Profile;
import com.dannyerikson.core.profile.ProfileScreen;
import com.dannyerikson.dashboard.components.SwipeCarousel;
import com.dannyerikson.views.CalendarView;
import com.dannyerikson.views.ChoresView;
import com.dannyerikson.views.FinanceView;
import com.dannyerikson.views.HomeView;
import com.dannyerikson.weather.WeatherView;

public final class CarouselFactory {

    private CarouselFactory() {
    }

    public static SwipeCarousel create(Profile profile) {
        SwipeCarousel carousel = new SwipeCarousel();

        for (ProfileScreen screen : profile.screens()) {
            switch (screen.screenType()) {
                case HOME ->
                    carousel.add(new HomeView(screen.profileScreenId()));

                case WEATHER ->
                    carousel.add(
                            new WeatherView(screen.profileScreenId())
                    );

                case CALENDAR ->
                    carousel.add(
                            new CalendarView(screen.profileScreenId())
                    );

                case FINANCE ->
                    carousel.add(
                            new FinanceView(screen.profileScreenId())
                    );
                case CHORES ->
                    carousel.add(
                            new ChoresView(screen.profileScreenId())
                    );
            }
        }

        return carousel;

    }
}
