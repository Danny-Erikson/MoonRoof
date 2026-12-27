package com.dannyerikson.dashboard;

import com.dannyerikson.dashboard.components.SwipeCarousel;
import com.dannyerikson.profile.Profile;
import com.dannyerikson.profile.ProfileService;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.Route;

@Route("")
public class DashboardView extends Div {

    private final Div carouselHost = new Div();
    private final ProfileService profileService = new ProfileService();

    public DashboardView() {
        setWidthFull();
        add(carouselHost);

        Profile home = profileService.findById(0);
        refreshCarousel(home);
        addTestProfilePicker(home);
    }

    // Temporary control. Keep it outside carouselHost so it survives each swap.
    private void addTestProfilePicker(Profile current) {
        Select<Profile> picker = new Select<>("Test profile");
        picker.setItemLabelGenerator(Profile::profileName);
        picker.setItems(profileService.findAll());
        picker.setValue(current);
        picker.addValueChangeListener(event -> {
            if (event.getValue() != null) {
                refreshCarousel(event.getValue());
            }
        });

        picker.setWidth("9rem");
        picker.getStyle()
                .set("position", "fixed")
                .set("top", "0.75rem")
                .set("left", "0.75rem")
                .set("z-index", "1")
                .set("background", "var(--vaadin-background-color, white)")
                .set("padding", "0.5rem")
                .set("border-radius", "0.5rem");
        add(picker);
    }

    private void refreshCarousel(Profile profile) {
        // Keep the current carousel visible until the new one is ready.
        SwipeCarousel next = CarouselFactory.create(profile);
        carouselHost.removeAll();
        carouselHost.add(next);
    }
}
