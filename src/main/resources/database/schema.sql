BEGIN IMMEDIATE;

-- Capture the state before creating tables. Never add sample accounts or restore
-- deleted screens in an existing database, even if all its rows were removed.
CREATE TEMP TABLE FirstRun AS
SELECT 1 WHERE NOT EXISTS (
    SELECT 1 FROM main.sqlite_schema WHERE type = 'table' AND name NOT GLOB 'sqlite_*'
);

CREATE TABLE IF NOT EXISTS Users (
    UserID INTEGER PRIMARY KEY AUTOINCREMENT,
    Username TEXT NOT NULL,
    PinHash TEXT NOT NULL
);

-- A profile is what the dashboard shows. Household mode has no user, so UserID is nullable.
CREATE TABLE IF NOT EXISTS Profiles (
    ProfileID INTEGER PRIMARY KEY AUTOINCREMENT,
    UserID INTEGER NULL,
    ProfileName TEXT NOT NULL,
    IsHousehold INTEGER NOT NULL DEFAULT 0 CHECK (IsHousehold IN (0, 1)),

    FOREIGN KEY (UserID) REFERENCES Users(UserID)
        ON DELETE CASCADE
);

-- Screens belong to a profile, not directly to a user.
CREATE TABLE IF NOT EXISTS Screens (
    ScreenID INTEGER PRIMARY KEY AUTOINCREMENT,
    ProfileID INTEGER NOT NULL,
    -- Keep this list in sync with dashboard.ScreenType.
    ScreenType TEXT NOT NULL CHECK (ScreenType IN ('HOME', 'WEATHER', 'CALENDAR', 'FINANCE', 'CHORES')),
    DisplayOrder INTEGER NOT NULL,

    FOREIGN KEY (ProfileID) REFERENCES Profiles(ProfileID)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Weather (
    ScreenID INTEGER PRIMARY KEY,
    Name TEXT NOT NULL,
    Latitude REAL NOT NULL CHECK (Latitude BETWEEN -90 AND 90),
    Longitude REAL NOT NULL CHECK (Longitude BETWEEN -180 AND 180),
    TempUnit TEXT NOT NULL CHECK (TempUnit IN ('C', 'F')),
    SpeedUnit TEXT NOT NULL CHECK (SpeedUnit IN ('KMH', 'MS', 'MPH', 'KNOTS')),
    PrecipitationUnit TEXT NOT NULL CHECK (PrecipitationUnit IN ('MILLIMETER', 'INCH')),

    FOREIGN KEY (ScreenID) REFERENCES Screens(ScreenID)
        ON DELETE CASCADE
);

-- Sample profiles for a new dashboard. PIN hashes use the existing PinHasher format.
INSERT INTO Users (UserID, Username, PinHash)
SELECT * FROM (VALUES
    (1, 'Danny', 'oGkLY+l9o8sCnMR1fW03Vw==$nftQTaaCh0dz9s+OxSEwplvQc7majXRVjl4tLUFXc04='),
    (2, 'Test', 'LtIKmB7dJuTw1dhABbNoqg==$AjUPha8WlfnYezjZAIlVIPZXyaOSTtHr6DHS1CVAEFU=')
) WHERE EXISTS (SELECT 1 FROM temp.FirstRun);

INSERT INTO Profiles (ProfileID, UserID, ProfileName, IsHousehold)
SELECT * FROM (VALUES
    (0, NULL, 'Home', 1),
    (1, 1, 'Danny', 0),
    (2, 2, 'Test', 0)
) WHERE EXISTS (SELECT 1 FROM temp.FirstRun);

INSERT INTO Screens (ScreenID, ProfileID, ScreenType, DisplayOrder)
SELECT * FROM (VALUES
    (1, 0, 'WEATHER', 0),
    (2, 0, 'CHORES', 1),
    (3, 0, 'CALENDAR', 2),
    (4, 1, 'WEATHER', 0),
    (5, 1, 'FINANCE', 1),
    (6, 1, 'CALENDAR', 2),
    (7, 2, 'CALENDAR', 0),
    (8, 2, 'WEATHER', 1)
) WHERE EXISTS (SELECT 1 FROM temp.FirstRun);

DROP TABLE temp.FirstRun;
COMMIT;
