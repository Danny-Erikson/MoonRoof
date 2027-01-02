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
    -- Keep this list in sync with com.dannyerikson.core.dashboard.ScreenType.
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
