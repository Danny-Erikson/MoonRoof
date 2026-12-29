package com.dannyerikson.profile;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.dannyerikson.dashboard.ScreenType;
import com.dannyerikson.database.DatabaseManager;

@Repository
public class ProfileRepository {

    private static final String SELECT_PROFILE = """
            SELECT ProfileID, UserID, ProfileName
            FROM Profiles
            WHERE ProfileID = ?
            """;

    private static final String SELECT_SCREENS = """
            SELECT ScreenID, ScreenType, DisplayOrder
            FROM Screens
            WHERE ProfileID = ?
            ORDER BY DisplayOrder
            """;

    private final DatabaseManager database;

    public ProfileRepository(DatabaseManager database) {
        this.database = database;
    }

    public List<Profile> findAll() {
        try (Connection conn = database.getConnection()) {

            List<Long> profileIds = new ArrayList<>();

            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT ProfileID FROM Profiles ORDER BY ProfileID")) {

                try (ResultSet rows = stmt.executeQuery()) {
                    while (rows.next()) {
                        profileIds.add(rows.getLong("ProfileID"));
                    }
                }
            }

            List<Profile> profiles = new ArrayList<>();
            for (long profileId : profileIds) {
                profiles.add(readProfile(conn, profileId));
            }

            return List.copyOf(profiles);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read profiles", e);
        }
    }

    public Profile findByProfileId(long profileId) {
        try (Connection conn = database.getConnection()) {
            return readProfile(conn, profileId);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read profile " + profileId, e);
        }
    }

    // Household mode is the profile used when nobody is signed in.
    public Profile findHousehold() {
        try (Connection conn = database.getConnection()) {

            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT ProfileID FROM Profiles WHERE IsHousehold = 1 ORDER BY ProfileID LIMIT 1");
                 ResultSet rows = stmt.executeQuery()) {

                if (!rows.next()) {
                    return null;
                }
                return readProfile(conn, rows.getLong("ProfileID"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read the household profile", e);
        }
    }

    public Profile findByUserId(long userId) {
        try (Connection conn = database.getConnection()) {

            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT ProfileID FROM Profiles WHERE UserID = ? ORDER BY ProfileID LIMIT 1")) {
                stmt.setLong(1, userId);

                try (ResultSet rows = stmt.executeQuery()) {
                    if (!rows.next()) {
                        return null;
                    }
                    return readProfile(conn, rows.getLong("ProfileID"));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read profile for user " + userId, e);
        }
    }

    // Screens come back in display order so the carousel matches the stored configuration.
    private Profile readProfile(Connection conn, long profileId) throws SQLException {

        String profileName;
        Long userId;

        try (PreparedStatement stmt = conn.prepareStatement(SELECT_PROFILE)) {
            stmt.setLong(1, profileId);

            try (ResultSet rows = stmt.executeQuery()) {
                if (!rows.next()) {
                    return null;
                }
                profileName = rows.getString("ProfileName");
                userId = nullableLong(rows, "UserID");
            }
        }

        List<ProfileScreen> screens = new ArrayList<>();

        try (PreparedStatement stmt = conn.prepareStatement(SELECT_SCREENS)) {
            stmt.setLong(1, profileId);

            try (ResultSet rows = stmt.executeQuery()) {
                while (rows.next()) {
                    screens.add(new ProfileScreen(
                            rows.getLong("ScreenID"),
                            ScreenType.valueOf(rows.getString("ScreenType")),
                            rows.getInt("DisplayOrder")));
                }
            }
        }

        return new Profile(profileId, userId, profileName, List.copyOf(screens));
    }

    private static Long nullableLong(ResultSet rows, String column) throws SQLException {
        long value = rows.getLong(column);
        return rows.wasNull() ? null : value;
    }
}
