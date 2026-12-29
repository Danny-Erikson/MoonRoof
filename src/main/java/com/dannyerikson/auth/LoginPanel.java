package com.dannyerikson.auth;

import com.dannyerikson.profile.User;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.shared.Registration;

/**
 * Overlay that slides down from the top edge. Pull down on any screen to open it:
 * sign-in list when nobody is signed in, a logout button when someone is.
 */
public class LoginPanel extends Div {

    private final LoginService loginService;

    private final Div backdrop = new Div();
    private final Div card = new Div();

    private User selectedUser;
    private Registration subscription;

    public LoginPanel(LoginService loginService) {
        this.loginService = loginService;

        addClassName("moonroof-panel");
        getElement().setAttribute("role", "dialog");
        getElement().setAttribute("aria-label", "Account menu");

        backdrop.addClassName("moonroof-panel-backdrop");
        backdrop.getElement().addEventListener("click", event -> close());

        card.addClassName("moonroof-panel-card");

        add(backdrop, card);
    }

    public void open() {
        render();
        addClassName("open");
        getElement().setAttribute("aria-hidden", "false");
    }

    public void close() {
        removeClassName("open");
        getElement().setAttribute("aria-hidden", "true");
        selectedUser = null;
    }

    public boolean isOpen() {
        return hasClassName("open");
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        subscription = loginService.addListener(user -> {
            getUI().ifPresent(ui -> ui.access(this::render));
        });
        render();
    }

    @Override
    protected void onDetach(DetachEvent detachEvent) {
        if (subscription != null) {
            subscription.remove();
            subscription = null;
        }
    }

    private void render() {
        card.removeAll();
        card.add(new H2("Account"));

        User current = loginService.currentUser();

        if (current != null) {
            card.add(new Span("Signed in as " + current.username()));

            Button logout = new Button("Log out");
            logout.addClickListener(event -> {
                loginService.logout();
                close();
            });

            card.add(logout);
            return;
        }

        card.add(new Span("Nobody is signed in — showing household screens."));

        for (User user : loginService.findAllUsers()) {
            Button pick = new Button(user.username());
            pick.addClickListener(event -> {
                selectedUser = user;
                render();
            });
            card.add(pick);
        }

        if (selectedUser == null) {
            return;
        }

        card.add(new Span("Signed in as " + selectedUser.username()));

        PasswordField pin = new PasswordField("PIN");
        pin.getElement().setAttribute("inputmode", "numeric");
        pin.setAutofocus(true);

        Button signIn = new Button("Sign in");
        signIn.addClickListener(event -> {
            if (loginService.login(selectedUser, pin.getValue())) {
                close();
            } else {
                Span error = new Span("Wrong PIN.");
                error.addClassName("moonroof-panel-error");
                card.add(error);
            }
        });

        card.add(pin, signIn);
    }
}
