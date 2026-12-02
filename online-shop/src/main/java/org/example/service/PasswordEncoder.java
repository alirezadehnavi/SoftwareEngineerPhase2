package org.example.service;

/** Turns a password into a saved form and checks a password against it (DIP). */
public interface PasswordEncoder {

    /** EFFECTS: returns a saved form of rawPassword. The plain password is not in it. */
    String encode(String rawPassword);

    /** EFFECTS: returns true if rawPassword is the password that made encodedPassword. */
    boolean matches(String rawPassword, String encodedPassword);
}
