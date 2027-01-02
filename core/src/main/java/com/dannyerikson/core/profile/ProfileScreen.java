package com.dannyerikson.core.profile;

import com.dannyerikson.core.dashboard.ScreenType;

public record ProfileScreen(
        long profileScreenId,
        ScreenType screenType,
        int displayOrder
        ) {}
