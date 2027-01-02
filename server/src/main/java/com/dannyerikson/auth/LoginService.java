package com.dannyerikson.auth;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import org.springframework.stereotype.Service;

import com.dannyerikson.core.profile.Profile;
import com.dannyerikson.core.profile.ProfileRepository;
import com.dannyerikson.core.profile.User;
import com.dannyerikson.core.profile.UserRepository;
import com.dannyerikson.core.security.PinHasher;
import com.vaadin.flow.shared.Registration;

/**
 * Device-global login state: one display, one signed-in user, one active profile.
 * Anyone watching the display sees the same profile, from whichever tab signed in.
 */
@Service
public class LoginService {

    private final UserRepository users;
    private final ProfileRepository profiles;

    private final List<Consumer<User>> listeners = new CopyOnWriteArrayList<>();

    private User currentUser;

    public LoginService(UserRepository users, ProfileRepository profiles) {
        this.users = users;
        this.profiles = profiles;
    }

    public List<User> findAllUsers() {
        return users.findAll();
    }

    public User currentUser() {
        return currentUser;
    }

    // Household screens while nobody is signed in, the user's own screens after signing in.
    public Profile activeProfile() {
        if (currentUser == null) {
            return profiles.findHousehold();
        }

        Profile own = profiles.findByUserId(currentUser.userId());
        return own != null ? own : profiles.findHousehold();
    }

    public boolean login(User user, String pin) {
        if (user == null || !PinHasher.matches(pin, user.pinHash())) {
            return false;
        }

        currentUser = user;
        notifyListeners();
        return true;
    }

    public void logout() {
        if (currentUser == null) {
            return;
        }

        currentUser = null;
        notifyListeners();
    }

    // Called from any UI thread; listeners must guard UI updates with ui.access().
    public Registration addListener(Consumer<User> listener) {
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }

    private void notifyListeners() {
        for (Consumer<User> listener : listeners) {
            listener.accept(currentUser);
        }
    }
}
