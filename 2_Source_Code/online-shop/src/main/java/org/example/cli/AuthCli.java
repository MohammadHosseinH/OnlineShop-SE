package org.example.cli;

import org.example.model.LoginSession;
import org.example.model.PasswordResetToken;
import org.example.service.AuthService;
import org.example.service.PasswordRecoveryService;
import org.example.service.RegistrationService;
import org.example.service.dto.RegistrationRequest;

/**
 * Terminal screens for registration, login, logout and password recovery.
 */
public class AuthCli {

    private final ConsoleIO io;
    private final RegistrationService registrationService;
    private final AuthService authService;
    private final PasswordRecoveryService passwordRecoveryService;
    private final SessionContext sessionContext;

    public AuthCli(ConsoleIO io, RegistrationService registrationService, AuthService authService,
                   PasswordRecoveryService passwordRecoveryService, SessionContext sessionContext) {
        this.io = io;
        this.registrationService = registrationService;
        this.authService = authService;
        this.passwordRecoveryService = passwordRecoveryService;
        this.sessionContext = sessionContext;
    }

    public void register() {
        io.printHeader("Register");
        io.printLine("Provide an e-mail and/or a phone number.");
        String fullName = io.readLine("Full name (optional)");
        String email = io.readLine("E-mail (optional)");
        String phone = io.readLine("Phone number (optional)");
        String password = io.readLine("Password (min 8 characters)");
        registrationService.register(new RegistrationRequest(fullName, email, phone, password));
        io.printSuccess("Account created. You can now log in.");
    }

    public void login() {
        io.printHeader("Login");
        String identifier = io.readLine("E-mail or phone number");
        String password = io.readLine("Password");
        LoginSession session = authService.login(identifier, password);
        sessionContext.start(session);
        io.printSuccess("Welcome" + welcomeName(session) + "!");
    }

    public void logout() {
        authService.logout(sessionContext.getSessionId());
        sessionContext.end();
        io.printSuccess("You have been logged out.");
    }

    public void recoverPassword() {
        io.printHeader("Password recovery");
        String identifier = io.readLine("E-mail or phone number of your account");
        PasswordResetToken token = passwordRecoveryService.requestPasswordReset(identifier);
        io.printLine("A reset link was 'sent' (simulated): https://online-shop.example/reset?token="
                + token.getToken());
        String enteredToken = io.readLine("Paste the token from the link");
        String newPassword = io.readLine("New password (min 8 characters)");
        passwordRecoveryService.resetPassword(enteredToken, newPassword);
        io.printSuccess("Password changed. You can now log in with the new password.");
    }

    private String welcomeName(LoginSession session) {
        String name = session.getUser().getFullName();
        return name.isBlank() ? "" : ", " + name;
    }
}
