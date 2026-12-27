package com.dannyerikson.profile;

import java.util.List;

public class ProfileService {

    private final ProfileRepository profileRepo = new ProfileRepository();

    public List<Profile> findAll() {
        return profileRepo.findAll();
    }

    public Profile findById(int index) {
        return profileRepo.findByIndex(index);
    }
}
