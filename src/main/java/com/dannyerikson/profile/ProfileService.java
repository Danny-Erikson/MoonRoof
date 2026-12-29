package com.dannyerikson.profile;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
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
