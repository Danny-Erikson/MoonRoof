package com.dannyerikson.profile;

import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {

    private static final RowMapper<User> USER = (row, index) -> new User(
            row.getLong("UserID"), row.getString("Username"), row.getString("PinHash"));

    private final JdbcClient jdbc;

    public UserRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<User> findAll() {
        return List.copyOf(jdbc.sql("SELECT UserID, Username, PinHash FROM Users ORDER BY UserID")
                .query(USER)
                .list());
    }

    public User findByUserId(long userId) {
        return jdbc.sql("SELECT UserID, Username, PinHash FROM Users WHERE UserID = :userId")
                .param("userId", userId)
                .query(USER)
                .optional()
                .orElse(null);
    }
}
