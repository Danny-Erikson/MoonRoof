package com.dannyerikson.core.profile;

import java.util.List;

public class ProfileService {

    private final ProfileRepository profileRepo;

    public ProfileService(ProfileRepository profileRepo) {
        this.profileRepo = profileRepo;
    }

    public List<Profile> findAll() {
        return profileRepo.findAll();
    }

    public Profile findByProfileId(long profileId) {
        return profileRepo.findByProfileId(profileId);
    }
}
