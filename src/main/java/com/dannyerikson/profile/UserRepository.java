package com.dannyerikson.profile;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.dannyerikson.database.DatabaseManager;

@Repository
public class UserRepository {

    private static final String SELECT_USER = """
            SELECT UserID, Username, PinHash
            FROM Users
            WHERE UserID = ?
            """;

    private static final String SELECT_ALL_USERS = """
            SELECT UserID, Username, PinHash
            FROM Users
            ORDER BY UserID
            """;

    private final DatabaseManager database;

    public UserRepository(DatabaseManager database) {
        this.database = database;
    }

    public List<User> findAll() {
        try (Connection conn = database.getConnection()) {

            List<User> users = new ArrayList<>();

            try (PreparedStatement stmt = conn.prepareStatement(SELECT_ALL_USERS);
                 ResultSet rows = stmt.executeQuery()) {

                while (rows.next()) {
                    users.add(new User(
                            rows.getLong("UserID"),
                            rows.getString("Username"),
                            rows.getString("PinHash")));
                }
            }

            return List.copyOf(users);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read users", e);
        }
    }

    public User findByUserId(long userId) {
        try (Connection conn = database.getConnection()) {

            try (PreparedStatement stmt = conn.prepareStatement(SELECT_USER)) {
                stmt.setLong(1, userId);

                try (ResultSet rows = stmt.executeQuery()) {
                    if (!rows.next()) {
                        return null;
                    }
                    return new User(
                            rows.getLong("UserID"),
                            rows.getString("Username"),
                            rows.getString("PinHash"));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read user " + userId, e);
        }
    }
}
