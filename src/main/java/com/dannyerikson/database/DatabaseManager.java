package com.dannyerikson.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.dannyerikson.dashboard.ScreenType;

import jakarta.annotation.PostConstruct;

@Component
public class DatabaseManager {

    private static final String URL = "jdbc:sqlite:Data.db";

    // Create a new database connection
    public Connection getConnection() throws SQLException {

        Connection conn = DriverManager.getConnection(URL);

        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            conn.close();
            throw e;
        }

        return conn;
    }

    // Initialize database on application startup
    @PostConstruct
    public void initialize() throws SQLException, IOException {

        String schema = loadSchema();

        schema = schema.replace("${SCREEN_TYPES}", getScreenTypes());

        // Statements are split on ";", so comments must be removed first — a semicolon
        // inside a comment would split the schema at the wrong place.
        schema = schema.lines()
                .filter(line -> !line.trim().startsWith("--"))
                .collect(Collectors.joining("\n"));

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {

            conn.setAutoCommit(false);

            try {
                for (String sql : schema.split(";")) {
                    if (!sql.isBlank()) {
                        stmt.execute(sql.trim());
                    }
                }

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Read schema.sql from resources
    private String loadSchema() throws IOException {

        try (InputStream stream = getClass()
                .getResourceAsStream("/database/schema.sql")) {

            if (stream == null) {
                throw new IOException("schema.sql not found");
            }

            return new String(
                    stream.readAllBytes(),
                    StandardCharsets.UTF_8
            );
        }
    }

    // Generate SQL-compatible list of screen types
    private String getScreenTypes() {

        return Arrays.stream(ScreenType.values())
                .map(type -> "'" + type.name() + "'")
                .collect(Collectors.joining(", "));
    }
}
