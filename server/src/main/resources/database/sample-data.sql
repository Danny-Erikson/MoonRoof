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
