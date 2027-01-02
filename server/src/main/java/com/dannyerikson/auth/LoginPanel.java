package com.dannyerikson.auth;

import com.dannyerikson.core.profile.User;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.shared.Registration;

/**
 * Overlay that slides down from the top edge. Pull down on any screen to open
 * it: sign-in list when nobody is signed in, a logout button when someone is.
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

        //! Logged in state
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

        //! Logged out state
        card.add(new Span("Nobody is signed in"));

        HorizontalLayout names = new HorizontalLayout();

        for (User user : loginService.findAllUsers()) {
            Button pick = new Button(user.username());
            pick.addClickListener(event -> {
                selectedUser = user;
                render();
            });
            names.add(pick);
        }

        card.add(names);

        if (selectedUser == null) {
            return;
        }

        //! Logging in state
        card.add(new Span("Sign in as " + selectedUser.username()));

        PasswordField pin = new PasswordField("PIN");
        pin.getElement().setAttribute("inputmode", "numeric");
        pin.setAutofocus(true);
        pin.setMaxLength(4);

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

        card.add(pin);
        renderPinPad(pin);
        card.add(signIn);
    }

    private void renderPinPad(PasswordField pin) {
        Div pinPad = new Div();
        pinPad.addClassName("moonroof-panel-pinpad");
        for (int i = 1; i <= 9; i++) {
            Button button = new Button(String.valueOf(i));
            pinPad.add(button);
            button.addClickListener(event
                    -> appendDigit(pin, button.getText())
            );
        }
        Button home = new Button(new Icon(VaadinIcon.HOME));
        home.addClickListener(event -> {
            selectedUser = null;
            render();
        });
        Button zero = new Button("0");
        zero.addClickListener(event
                -> appendDigit(pin, zero.getText())
        );
        Button back = new Button(new Icon(VaadinIcon.ARROW_LEFT));
        back.addClickListener(event -> {
            if (!pin.getValue().isEmpty()) {
                pin.setValue(pin.getValue().substring(0, pin.getValue().length() - 1));
            }
        });
        pinPad.add(home, zero, back);

        card.add(pinPad);
    }

    private void appendDigit(PasswordField pin, String digit) {
        if (pin.getValue().length() < pin.getMaxLength()) {
            pin.setValue(pin.getValue() + digit);
        }
    }
}
