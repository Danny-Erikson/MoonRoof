package com.dannyerikson.core.database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

import com.dannyerikson.core.dashboard.ScreenType;
import com.dannyerikson.core.security.PinHasher;

/** Creates a new dashboard file without running the server's sample-data scripts. */
public final class DashboardSetup {

    private record Member(String name, String pinHash, List<ScreenType> screens) {}

    private final List<ScreenType> household;
    private final List<Member> members = new ArrayList<>();

    public DashboardSetup(List<ScreenType> household) {
        this.household = copyScreens(household, "Household");
    }

    public void addUser(String username, String pin, List<ScreenType> screens) {
        String name = username.strip();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Enter a name for each user.");
        }
        if (members.stream().anyMatch(member -> member.name().equalsIgnoreCase(name))) {
            throw new IllegalArgumentException("Choose a different name for each user.");
        }
        if (pin == null || !pin.matches("[0-9]{4}")) {
            throw new IllegalArgumentException("Enter a four-digit PIN for " + name + ".");
        }
        members.add(new Member(name, PinHasher.hash(pin), copyScreens(screens, name)));
    }

    private static List<ScreenType> copyScreens(List<ScreenType> screens, String name) {
        if (screens.isEmpty()) {
            throw new IllegalArgumentException("Add at least one screen for " + name + ".");
        }
        return List.copyOf(screens);
    }

    /** Publish only a complete, closed database. An existing destination is never replaced. */
    public void create(Path destination) throws IOException, SQLException {
        Path file = destination.toAbsolutePath();
        Path temporary = Files.createTempFile(file.getParent(), ".moonroof-", ".db");
        try {
            writeDatabase(temporary);
            Files.move(temporary, file);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private void writeDatabase(Path file) throws SQLException {
        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + file)) {
            var jdbc = JdbcClient.create(new SingleConnectionDataSource(connection, true));
            jdbc.sql("PRAGMA foreign_keys = ON").update();
            connection.setAutoCommit(false);
            try {
                ScriptUtils.executeSqlScript(connection, new ClassPathResource("database/schema.sql"));
                jdbc.sql("INSERT INTO Profiles (ProfileID, ProfileName, IsHousehold) VALUES (0, 'Home', 1)")
                        .update();
                addScreens(jdbc, 0, household);
                int id = 0;
                for (Member member : members) {
                    id++;
                    jdbc.sql("INSERT INTO Users (UserID, Username, PinHash) VALUES (?, ?, ?)")
                            .params(id, member.name(), member.pinHash()).update();
                    jdbc.sql("INSERT INTO Profiles (ProfileID, UserID, ProfileName) VALUES (?, ?, ?)")
                            .params(id, id, member.name()).update();
                    addScreens(jdbc, id, member.screens());
                }
                connection.commit();
            } catch (SQLException | RuntimeException failure) {
                connection.rollback();
                throw failure;
            }
        }
    }

    private static void addScreens(JdbcClient jdbc, int profileId, List<ScreenType> screens) {
        for (int index = 0; index < screens.size(); index++) {
            jdbc.sql("INSERT INTO Screens (ProfileID, ScreenType, DisplayOrder) VALUES (?, ?, ?)")
                    .params(profileId, screens.get(index).name(), index).update();
        }
    }
}
