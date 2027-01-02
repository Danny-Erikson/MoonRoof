package com.dannyerikson.core.profile;

public record User(
        long userId,
        String username,
        String pinHash
        ) {}
