package org.example.cli;

import org.example.model.User;
import org.example.service.AuthService;

/** Register, login and forgot password menus. */
public class AuthMenu {

    private final ConsoleIO io;
    private final AuthService authService;

    public AuthMenu(ConsoleIO io, AuthService authService) {
        this.io = io;
        this.authService = authService;
    }

    public void register() {
        io.printTitle("Register");
        io.printLine("Enter email or phone number (or both).");
        String fullName = io.readLine("Full name: ");
        String email = io.readLine("Email (optional): ");
        String phone = io.readLine("Mobile number (optional): ");
        String password = io.readLine("Password: ");

        User user = authService.register(fullName, email, phone, password);
        io.printLine("Account created. Welcome " + user.getFullName() + "!");
        authService.login(user.hasLoginName(email) ? email : phone, password);
    }

    public void login() {
        io.printTitle("Login");
        String loginName = io.readLine("Email or mobile number: ");
        String password = io.readLine("Password: ");
        User user = authService.login(loginName, password);
        io.printLine("Hello " + user.getFullName() + "!");
    }

    public void logout() {
        authService.logout();
        io.printLine("You are logged out.");
    }

    public void forgotPassword() {
        io.printTitle("Forgot password");
        String loginName = io.readLine("Email or mobile number: ");
        String code = authService.requestPasswordReset(loginName);
        // no real SMS in this phase, so the code is just printed
        io.printLine("A reset code was sent to you. (code: " + code + ")");
        String enteredCode = io.readLine("Reset code: ");
        String newPassword = io.readLine("New password: ");
        authService.resetPassword(loginName, enteredCode, newPassword);
        io.printLine("Password changed. You can log in now.");
    }
}
