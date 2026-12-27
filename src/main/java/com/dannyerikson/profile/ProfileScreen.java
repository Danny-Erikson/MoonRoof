package com.dannyerikson.profile;

import com.dannyerikson.dashboard.ScreenType;

public record ProfileScreen(
        long profileScreenId,
        ScreenType screenType,
        int displayOrder
        ) {}
