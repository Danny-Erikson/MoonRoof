package com.dannyerikson;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import com.dannyerikson.auth.LoginService;
import com.dannyerikson.dashboard.CarouselFactory;
import com.dannyerikson.database.DatabaseManager;
import com.dannyerikson.profile.ProfileRepository;
import com.dannyerikson.profile.ProfileService;
import com.dannyerikson.profile.UserRepository;

class DashboardStartupTest {

    @Test
    void springLoadsLoginServiceAndBuildsHouseholdScreens(@TempDir Path directory) {
        // Spring runs the real schema initializer against a disposable database.
        String url = "jdbc:sqlite:" + directory.resolve("test.db");
        try (var context = new AnnotationConfigApplicationContext()) {
            context.registerBean(DatabaseManager.class, () -> new DatabaseManager() {
                @Override
                public Connection getConnection() throws SQLException {
                    return DriverManager.getConnection(url);
                }
            });
            context.register(LoginService.class, UserRepository.class,
                    ProfileRepository.class, ProfileService.class);
            context.refresh();

            var login = context.getBean(LoginService.class);
            assertNull(login.currentUser());
            assertFalse(login.findAllUsers().isEmpty());

            var household = login.activeProfile();
            assertNotNull(household);
            assertNull(household.userId());
            assertEquals(household, context.getBean(ProfileService.class)
                    .findByProfileId(household.profileId()));
            assertFalse(household.screens().isEmpty());
            var carousel = CarouselFactory.create(household);
            assertEquals(household.screens().size(), carousel.getElement().getChildCount());
        }
    }
}
