package com.dannyerikson.profile;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.support.DataAccessUtils;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.dannyerikson.dashboard.ScreenType;

@Repository
public class ProfileRepository {

    private static final String SELECT_PROFILES = """
            SELECT p.ProfileID, p.UserID, p.ProfileName, s.ScreenID, s.ScreenType, s.DisplayOrder
            FROM Profiles p
            LEFT JOIN Screens s ON s.ProfileID = p.ProfileID
            """;
    private static final String ORDER_BY = " ORDER BY p.ProfileID, s.DisplayOrder, s.ScreenID";

    private final JdbcClient jdbc;

    public ProfileRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Profile> findAll() {
        return readProfiles(jdbc.sql(SELECT_PROFILES + ORDER_BY));
    }

    public Profile findByProfileId(long profileId) {
        String sql = SELECT_PROFILES + "WHERE p.ProfileID = :profileId" + ORDER_BY;
        return readOne(jdbc.sql(sql).param("profileId", profileId));
    }

    // Select the first matching profile before joining, so we keep all of its screens.
    public Profile findHousehold() {
        String sql = SELECT_PROFILES + """
                WHERE p.ProfileID = (SELECT MIN(ProfileID) FROM Profiles WHERE IsHousehold = 1)
                """ + ORDER_BY;
        return readOne(jdbc.sql(sql));
    }

    public Profile findByUserId(long userId) {
        String sql = SELECT_PROFILES + """
                WHERE p.ProfileID = (SELECT MIN(ProfileID) FROM Profiles WHERE UserID = :userId)
                """ + ORDER_BY;
        return readOne(jdbc.sql(sql).param("userId", userId));
    }

    private static Profile readOne(JdbcClient.StatementSpec query) {
        return DataAccessUtils.singleResult(readProfiles(query));
    }

    private record ProfileInfo(long id, Long userId, String name) {}

    // A LEFT JOIN keeps profiles with no screens. Group the ordered rows in one pass.
    private static List<Profile> readProfiles(JdbcClient.StatementSpec query) {
        Map<ProfileInfo, List<ProfileScreen>> profiles = new LinkedHashMap<>();
        query.query(row -> {
            // SQLite's typed getObject rejects SQL NULL for the household's UserID.
            long id = row.getLong("UserID");
            Long userId = row.wasNull() ? null : id;
            var info = new ProfileInfo(row.getLong("ProfileID"), userId, row.getString("ProfileName"));
            var screens = profiles.computeIfAbsent(info, ignored -> new ArrayList<>());
            long screenId = row.getLong("ScreenID");
            if (!row.wasNull()) {
                screens.add(new ProfileScreen(screenId, ScreenType.valueOf(row.getString("ScreenType")),
                        row.getInt("DisplayOrder")));
            }
        });

        return profiles.entrySet().stream().map(entry -> {
            var info = entry.getKey();
            return new Profile(info.id(), info.userId(), info.name(), List.copyOf(entry.getValue()));
        }).toList();
    }
}
