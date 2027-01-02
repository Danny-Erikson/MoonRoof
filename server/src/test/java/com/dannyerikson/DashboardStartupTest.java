package com.dannyerikson;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceInitializationAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.JdbcClientAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.JdbcTemplateAutoConfiguration;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;

import com.dannyerikson.auth.LoginService;
import com.dannyerikson.core.dashboard.ScreenType;
import com.dannyerikson.core.database.DashboardSetup;
import com.dannyerikson.core.profile.Profile;
import com.dannyerikson.core.profile.ProfileRepository;
import com.dannyerikson.core.profile.ProfileScreen;
import com.dannyerikson.core.profile.ProfileService;
import com.dannyerikson.core.profile.User;
import com.dannyerikson.core.profile.UserRepository;
import com.dannyerikson.core.security.PinHasher;
import com.dannyerikson.dashboard.CarouselFactory;

class DashboardStartupTest {

    // Use Boot's JDBC configuration and the real application.properties without a Vaadin server.
    @TestConfiguration(proxyBeanMethods = false)
    @ImportAutoConfiguration({ DataSourceAutoConfiguration.class, DataSourceInitializationAutoConfiguration.class,
            JdbcTemplateAutoConfiguration.class, JdbcClientAutoConfiguration.class })
    @Import({ DashboardDataConfiguration.class, LoginService.class })
    static class DatabaseTestConfig {}

    @TempDir
    Path directory;

    private ConfigurableApplicationContext startDashboard() {
        return new SpringApplicationBuilder(DatabaseTestConfig.class)
                .web(WebApplicationType.NONE)
                .run("--spring.datasource.url=jdbc:sqlite:" + directory.resolve("test.db"),
                        "--spring.main.banner-mode=off", "--logging.level.root=WARN");
    }

    @Test
    void springLoadsLoginServiceAndBuildsHouseholdScreens() {
        try (var context = startDashboard()) {
            var login = context.getBean(LoginService.class);
            assertNull(login.currentUser());
            assertEquals(List.of(1L, 2L), login.findAllUsers().stream().map(User::userId).toList());

            var household = login.activeProfile();
            assertNotNull(household);
            assertNull(household.userId());
            var profiles = context.getBean(ProfileService.class);
            assertEquals(household, profiles.findByProfileId(household.profileId()));
            assertEquals(List.of(0L, 1L, 2L), profiles.findAll().stream().map(Profile::profileId).toList());
            assertEquals(List.of(ScreenType.WEATHER, ScreenType.CHORES, ScreenType.CALENDAR),
                    household.screens().stream().map(ProfileScreen::screenType).toList());
            var carousel = CarouselFactory.create(household);
            assertEquals(household.screens().size(), carousel.getElement().getChildCount());
        }
    }

    @Test
    void loginLoadsTheFirstUserProfileAndLogoutReturnsHome() {
        try (var context = startDashboard()) {
            var jdbc = context.getBean(JdbcClient.class);
            jdbc.sql("UPDATE Users SET PinHash = ? WHERE UserID = 1").param(PinHasher.hash("2104")).update();
            jdbc.sql("INSERT INTO Profiles (ProfileID, UserID, ProfileName) VALUES (9, 1, 'Other')").update();

            var users = context.getBean(UserRepository.class);
            var login = context.getBean(LoginService.class);
            var user = users.findByUserId(1);
            assertFalse(login.login(user, "0000"));
            assertTrue(login.login(user, "2104"));
            var own = login.activeProfile();
            assertEquals(1L, own.profileId());
            assertEquals(user.userId(), own.userId());
            assertEquals(3, own.screens().size());
            login.logout();
            assertEquals(0L, login.activeProfile().profileId());
        }
    }

    @Test
    void restartPreservesEditsAndDoesNotRecreateDeletedSampleRows() {
        try (var context = startDashboard()) {
            var jdbc = context.getBean(JdbcClient.class);
            jdbc.sql("UPDATE Users SET Username = 'Renamed' WHERE UserID = 1").update();
            jdbc.sql("DELETE FROM Users WHERE UserID = 2").update();
            jdbc.sql("DELETE FROM Screens WHERE ProfileID = 1").update();
            jdbc.sql("UPDATE Screens SET DisplayOrder = -1 WHERE ScreenID = 3").update();
        }

        try (var context = startDashboard()) {
            var users = context.getBean(UserRepository.class);
            var profiles = context.getBean(ProfileRepository.class);
            assertEquals("Renamed", users.findByUserId(1).username());
            assertNull(users.findByUserId(2));
            assertNull(profiles.findByUserId(2));
            assertNull(profiles.findByProfileId(2));
            assertEquals(2, profiles.findAll().size());
            assertTrue(profiles.findByUserId(1).screens().isEmpty());
            assertEquals(List.of(3L, 1L, 2L), profiles.findHousehold().screens().stream()
                    .map(ProfileScreen::profileScreenId).toList());
        }
    }

    @Test
    void studioDatabaseSurvivesStartupAndRestartWithoutSampleData() throws Exception {
        var setup = new DashboardSetup(List.of(ScreenType.CHORES, ScreenType.HOME));
        var personal = List.of(ScreenType.WEATHER, ScreenType.FINANCE, ScreenType.WEATHER);
        setup.addUser("Alex", "0037", personal);
        setup.create(directory.resolve("test.db"));

        for (int run = 0; run < 2; run++) {
            try (var context = startDashboard()) {
                var login = context.getBean(LoginService.class);
                assertEquals(List.of("Alex"), login.findAllUsers().stream().map(User::username).toList());
                assertEquals(List.of(ScreenType.CHORES, ScreenType.HOME),
                        login.activeProfile().screens().stream().map(ProfileScreen::screenType).toList());
                assertTrue(login.login(login.findAllUsers().getFirst(), "0037"));
                assertEquals(personal, login.activeProfile().screens().stream().map(ProfileScreen::screenType).toList());
                assertEquals(3, CarouselFactory.create(login.activeProfile()).getElement().getChildCount());
            }
        }
    }

    @Test
    void householdOnlyExportStaysFreeOfSampleUsers() throws Exception {
        new DashboardSetup(List.of(ScreenType.CALENDAR)).create(directory.resolve("test.db"));
        try (var context = startDashboard()) {
            var login = context.getBean(LoginService.class);
            assertTrue(login.findAllUsers().isEmpty());
            assertEquals(ScreenType.CALENDAR, login.activeProfile().screens().getFirst().screenType());
        }
    }

    @Test
    void sqliteEnforcesScreenTypesAndCascadesThroughWeather() {
        try (var context = startDashboard()) {
            var jdbc = context.getBean(JdbcClient.class);
            assertEquals(1, jdbc.sql("PRAGMA foreign_keys").query(Integer.class).single());
            for (ScreenType type : ScreenType.values()) {
                jdbc.sql("INSERT INTO Screens (ProfileID, ScreenType, DisplayOrder) VALUES (1, ?, 9)")
                        .param(type.name()).update();
            }
            assertThrows(DataAccessException.class, () -> jdbc.sql(
                    "INSERT INTO Screens (ProfileID, ScreenType, DisplayOrder) VALUES (1, 'INVALID', 9)").update());
            assertThrows(DataAccessException.class, () -> jdbc.sql(
                    "INSERT INTO Screens (ProfileID, ScreenType, DisplayOrder) VALUES (999, 'HOME', 9)").update());

            jdbc.sql("""
                    INSERT INTO Weather (ScreenID, Name, Latitude, Longitude, TempUnit, SpeedUnit, PrecipitationUnit)
                    VALUES (4, 'Local', 34.05, -118.24, 'F', 'MPH', 'INCH')
                    """).update();
            jdbc.sql("DELETE FROM Users WHERE UserID = 1").update();
            assertEquals(0, jdbc.sql("SELECT COUNT(*) FROM Screens WHERE ProfileID = 1").query(Integer.class).single());
            assertEquals(0, jdbc.sql("SELECT COUNT(*) FROM Weather").query(Integer.class).single());
        }
    }
}
