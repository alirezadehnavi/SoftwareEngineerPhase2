package org.example.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.example.model.Address;
import org.example.model.AddressDetails;
import org.example.model.Email;
import org.example.model.PhoneNumber;
import org.example.model.ShopException;
import org.example.model.User;

/** Users, profile and addresses. */
public class UserService {

    private final Map<String, User> users = new LinkedHashMap<>();
    private final IdGenerator idGenerator;

    public UserService(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    public void addUser(User user) {
        users.put(user.getId(), user);
    }

    public User findById(String userId) {
        User user = users.get(userId);
        if (user == null) {
            throw new ShopException("User not found.");
        }
        return user;
    }

    public Optional<User> findByLoginName(String loginName) {
        for (User user : users.values()) {
            if (user.hasLoginName(loginName)) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    // exceptUserId (can be null) is the user that is editing
    public boolean isEmailTaken(Email email, String exceptUserId) {
        if (email == null) {
            return false;
        }
        for (User user : users.values()) {
            boolean otherUser = !user.getId().equals(exceptUserId);
            if (otherUser && email.equals(user.getEmail())) {
                return true;
            }
        }
        return false;
    }

    public boolean isPhoneTaken(PhoneNumber phone, String exceptUserId) {
        if (phone == null) {
            return false;
        }
        for (User user : users.values()) {
            boolean otherUser = !user.getId().equals(exceptUserId);
            if (otherUser && phone.equals(user.getPhone())) {
                return true;
            }
        }
        return false;
    }

    public User updateProfile(String userId, String fullName, String email, String phone) {
        User user = findById(userId);
        Email newEmail = Email.parseOptional(email);
        PhoneNumber newPhone = PhoneNumber.parseOptional(phone);
        if (isEmailTaken(newEmail, userId)) {
            throw new ShopException("This email is used by another account.");
        }
        if (isPhoneTaken(newPhone, userId)) {
            throw new ShopException("This phone number is used by another account.");
        }
        user.updateProfile(fullName, newEmail, newPhone);
        return user;
    }

    public List<Address> getAddresses(String userId) {
        return findById(userId).getAddresses();
    }

    public Address addAddress(String userId, AddressDetails details) {
        User user = findById(userId);
        Address address = new Address(idGenerator.nextId("A"), details);
        user.addAddress(address);
        return address;
    }

    public void editAddress(String userId, String addressId, AddressDetails details) {
        findById(userId).findAddress(addressId).updateDetails(details);
    }

    public void removeAddress(String userId, String addressId) {
        findById(userId).removeAddress(addressId);
    }

    public void setDefaultAddress(String userId, String addressId) {
        findById(userId).setDefaultAddress(addressId);
    }
}
