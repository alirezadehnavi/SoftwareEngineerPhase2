package org.example.service;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.example.model.ShopException;
import org.example.model.User;

/** Forgot password: a one-time code is made and then used to set a new password. */
public class PasswordResetService {

    private static final int RESET_CODE_BOUND = 1_000_000;

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom random = new SecureRandom();
    // key is the user id, a code is removed after it is used
    private final Map<String, String> resetCodes = new HashMap<>();

    public PasswordResetService(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    // in a real shop this code would be sent by SMS or email
    public String requestPasswordReset(String loginName) {
        User user = findUser(loginName);
        String code = String.format(Locale.ROOT, "%06d", random.nextInt(RESET_CODE_BOUND));
        resetCodes.put(user.getId(), code);
        return code;
    }

    public void resetPassword(String loginName, String code, String newPassword) {
        User user = findUser(loginName);
        String savedCode = resetCodes.get(user.getId());
        if (savedCode == null || !savedCode.equals(code)) {
            throw new ShopException("Reset code is not correct.");
        }
        PasswordPolicy.check(newPassword);
        user.changePassword(passwordEncoder.encode(newPassword));
        userService.saveUser(user);
        resetCodes.remove(user.getId());
    }

    private User findUser(String loginName) {
        return userService.findByLoginName(loginName == null ? "" : loginName.trim())
                .orElseThrow(() -> new ShopException("No account with this email/phone."));
    }
}
