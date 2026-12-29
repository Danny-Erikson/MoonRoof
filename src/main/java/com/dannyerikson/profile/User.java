package com.dannyerikson.profile;

public record User(
        long userId,
        String username,
        String pinHash
        ) {}
