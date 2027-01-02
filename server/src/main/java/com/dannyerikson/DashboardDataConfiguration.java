package com.dannyerikson;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

import com.dannyerikson.core.profile.ProfileRepository;
import com.dannyerikson.core.profile.ProfileService;
import com.dannyerikson.core.profile.UserRepository;

/** Let Boot supply the JdbcClient while keeping the shared classes usable without a container. */
@Configuration(proxyBeanMethods = false)
public class DashboardDataConfiguration {

    @Bean
    UserRepository userRepository(JdbcClient jdbc) {
        return new UserRepository(jdbc);
    }

    @Bean
    ProfileRepository profileRepository(JdbcClient jdbc) {
        return new ProfileRepository(jdbc);
    }

    @Bean
    ProfileService profileService(ProfileRepository profiles) {
        return new ProfileService(profiles);
    }
}
