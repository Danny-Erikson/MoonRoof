package com.dannyerikson.profile;

import java.util.ArrayList;
import java.util.List;

import com.dannyerikson.dashboard.ScreenType;

public class ProfileRepository {

    // Temporary in-memory storage until database integration
    private final List<Profile> profiles = new ArrayList<>();

    public ProfileRepository() {

        profiles.add(new Profile(
                0L,
                null,
                "Home",
                List.of(
                        new ProfileScreen(1L, ScreenType.WEATHER, 0),
                        new ProfileScreen(2L, ScreenType.CHORES, 1),
                        new ProfileScreen(3L, ScreenType.CALENDAR, 2)
                )
        ));

        profiles.add(new Profile(
                1L,
                1L,
                "Danny",
                List.of(
                        new ProfileScreen(4L, ScreenType.WEATHER, 0),
                        new ProfileScreen(5L, ScreenType.FINANCE, 1),
                        new ProfileScreen(6L, ScreenType.CALENDAR, 2)
                )
        ));

        profiles.add(new Profile(
                2L,
                2L,
                "Test",
                List.of(
                        new ProfileScreen(7L, ScreenType.CALENDAR, 0),
                        new ProfileScreen(8L, ScreenType.WEATHER, 1)
                )
        ));
    }

    public List<Profile> findAll() {
        return List.copyOf(profiles);
    }

    public Profile findByIndex(int index) {
        return profiles.get(index);
    }
}
