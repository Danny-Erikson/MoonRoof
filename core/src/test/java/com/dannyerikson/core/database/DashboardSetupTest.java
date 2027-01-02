package com.dannyerikson.core.database;

import static com.dannyerikson.core.dashboard.ScreenType.CALENDAR;
import static com.dannyerikson.core.dashboard.ScreenType.CHORES;
import static com.dannyerikson.core.dashboard.ScreenType.FINANCE;
import static com.dannyerikson.core.dashboard.ScreenType.HOME;
import static com.dannyerikson.core.dashboard.ScreenType.WEATHER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import com.dannyerikson.core.profile.ProfileRepository;
import com.dannyerikson.core.profile.ProfileScreen;
import com.dannyerikson.core.profile.User;
import com.dannyerikson.core.profile.UserRepository;
import com.dannyerikson.core.security.PinHasher;

class DashboardSetupTest {

    @TempDir
    Path directory;

    @Test
    void sharedRepositoriesReadNewUsersAndOrderedScreens() throws Exception {
        var file = directory.resolve("MoonRoof test.db");
        var setup = new DashboardSetup(List.of(WEATHER, CALENDAR, WEATHER));
        setup.addUser(" Alex ", "0012", List.of(FINANCE, HOME));
        setup.addUser("Sam", "4567", List.of(CHORES));
        setup.create(file);

        var jdbc = JdbcClient.create(new DriverManagerDataSource("jdbc:sqlite:" + file));
        var users = new UserRepository(jdbc).findAll();
        assertEquals(List.of("Alex", "Sam"), users.stream().map(User::username).toList());
        assertTrue(PinHasher.matches("0012", users.getFirst().pinHash()));
        assertFalse(PinHasher.matches("0012", users.getLast().pinHash()));
        var profiles = new ProfileRepository(jdbc);
        assertEquals(List.of(WEATHER, CALENDAR, WEATHER), profiles.findHousehold().screens().stream()
                .map(ProfileScreen::screenType).toList());
        assertEquals(List.of(0, 1), profiles.findByUserId(users.getFirst().userId()).screens().stream()
                .map(ProfileScreen::displayOrder).toList());
        assertEquals(CHORES, profiles.findByUserId(users.getLast().userId()).screens().getFirst().screenType());
        assertEquals("ok", jdbc.sql("PRAGMA integrity_check").query(String.class).single());
        assertTrue(jdbc.sql("PRAGMA foreign_key_check").query().listOfRows().isEmpty());
    }

    @Test
    void existingFileIsPreservedAndTemporaryFileIsRemoved() throws Exception {
        var file = Files.writeString(directory.resolve("Data.db"), "keep me");
        var setup = new DashboardSetup(List.of(HOME));
        assertThrows(FileAlreadyExistsException.class, () -> setup.create(file));
        assertEquals("keep me", Files.readString(file));
        try (var files = Files.list(directory)) {
            assertEquals(List.of(file), files.toList());
        }
    }

    @Test
    void invalidLayoutsCannotBeExported() {
        assertThrows(IllegalArgumentException.class, () -> new DashboardSetup(List.of()));
        var setup = new DashboardSetup(List.of(HOME));
        assertThrows(IllegalArgumentException.class, () -> setup.addUser(" ", "1234", List.of(HOME)));
        assertThrows(IllegalArgumentException.class, () -> setup.addUser("Sam", "12x4", List.of(HOME)));
        assertThrows(IllegalArgumentException.class, () -> setup.addUser("Sam", "1234", List.of()));
        setup.addUser("Sam", "1234", List.of(HOME));
        assertThrows(IllegalArgumentException.class, () -> setup.addUser(" sam ", "4321", List.of(HOME)));
    }
}
