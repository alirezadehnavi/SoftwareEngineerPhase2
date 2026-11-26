package org.example.service;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.example.model.Email;
import org.example.model.PhoneNumber;
import org.example.model.ShopException;
import org.example.model.User;
import org.example.model.UserRole;

/** Register, login, logout and password reset. Also keeps the current user. */
public class AuthService {

    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final int RESET_CODE_BOUND = 1_000_000;

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final IdGenerator idGenerator;
    private final SecureRandom random = new SecureRandom();
    // key is the user id
    private final Map<String, String> resetCodes = new HashMap<>();
    private User currentUser;

    public AuthService(UserService userService, PasswordEncoder passwordEncoder,
            IdGenerator idGenerator) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.idGenerator = idGenerator;
    }

    /** New customer account. Needs email or phone (or both) that is not used yet. */
    public User register(String fullName, String email, String phone, String password) {
        return createAccount(fullName, email, phone, password, UserRole.CUSTOMER);
    }

    public User createAdmin(String fullName, String email, String password) {
        return createAccount(fullName, email, null, password, UserRole.ADMIN);
    }

    public User login(String loginName, String password) {
        if (isBlank(loginName) || isBlank(password)) {
            throw new ShopException("Email/phone and password cannot be empty.");
        }
        User user = userService.findByLoginName(loginName.trim())
                .orElseThrow(() -> new ShopException("Email/phone or password is wrong."));
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new ShopException("Email/phone or password is wrong.");
        }
        if (!user.isActive()) {
            throw new ShopException("This account is not active.");
        }
        currentUser = user;
        return user;
    }

    public void logout() {
        currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public User getCurrentUser() {
        if (currentUser == null) {
            throw new ShopException("Please log in first.");
        }
        return currentUser;
    }

    // in a real shop this code would be sent by SMS or email
    public String requestPasswordReset(String loginName) {
        User user = userService.findByLoginName(loginName == null ? "" : loginName.trim())
                .orElseThrow(() -> new ShopException("No account with this email/phone."));
        String code = String.format(Locale.ROOT, "%06d", random.nextInt(RESET_CODE_BOUND));
        resetCodes.put(user.getId(), code);
        return code;
    }

    public void resetPassword(String loginName, String code, String newPassword) {
        User user = userService.findByLoginName(loginName == null ? "" : loginName.trim())
                .orElseThrow(() -> new ShopException("No account with this email/phone."));
        String savedCode = resetCodes.get(user.getId());
        if (savedCode == null || !savedCode.equals(code)) {
            throw new ShopException("Reset code is not correct.");
        }
        checkPassword(newPassword);
        user.changePassword(passwordEncoder.encode(newPassword));
        resetCodes.remove(user.getId());
    }

    private User createAccount(String fullName, String email, String phone,
            String password, UserRole role) {
        Email parsedEmail = Email.parseOptional(email);
        PhoneNumber parsedPhone = PhoneNumber.parseOptional(phone);
        checkPassword(password);
        if (userService.isEmailTaken(parsedEmail, null)) {
            throw new ShopException("This email is already registered.");
        }
        if (userService.isPhoneTaken(parsedPhone, null)) {
            throw new ShopException("This phone number is already registered.");
        }
        String passwordHash = passwordEncoder.encode(password);
        User user = idGenerator.create("U",
                id -> new User(id, fullName, parsedEmail, parsedPhone, passwordHash, role));
        userService.addUser(user);
        return user;
    }

    private void checkPassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new ShopException("Password must have at least "
                    + MIN_PASSWORD_LENGTH + " characters.");
        }
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
