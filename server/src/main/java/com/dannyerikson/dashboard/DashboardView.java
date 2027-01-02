package com.dannyerikson.dashboard;

import com.dannyerikson.auth.LoginPanel;
import com.dannyerikson.auth.LoginService;
import com.dannyerikson.core.profile.Profile;
import com.dannyerikson.dashboard.components.SwipeCarousel;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.shared.Registration;

@Route("")
public class DashboardView extends Div {

    private final Div carouselHost = new Div();
    private final LoginService loginService;
    private final LoginPanel loginPanel;

    private Registration subscription;

    public DashboardView(LoginService loginService) {
        this.loginService = loginService;
        this.loginPanel = new LoginPanel(loginService);

        setWidthFull();
        add(carouselHost, loginPanel);

        // Device-global state: a sign-in from any tab rebuilds every open dashboard.
        subscription = loginService.addListener(user -> {
            getUI().ifPresent(ui -> ui.access(() -> refreshCarousel(loginService.activeProfile())));
        });

        refreshCarousel(loginService.activeProfile());
    }

    @Override
    protected void onDetach(DetachEvent detachEvent) {
        if (subscription != null) {
            subscription.remove();
            subscription = null;
        }
    }

    private void refreshCarousel(Profile profile) {
        if (profile == null) {
            return;
        }

        // Keep the current carousel visible until the new one is ready.
        SwipeCarousel next = CarouselFactory.create(profile);
        next.onPullDown(() -> loginPanel.open());

        carouselHost.removeAll();
        carouselHost.add(next);
    }
}
