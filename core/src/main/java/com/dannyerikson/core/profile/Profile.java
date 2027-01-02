package com.dannyerikson.core.profile;

import java.util.List;

public record Profile(
        long profileId,
        Long userId,
        String profileName,
        List<ProfileScreen> screens
        ) {}
