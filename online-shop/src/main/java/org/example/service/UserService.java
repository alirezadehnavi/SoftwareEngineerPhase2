package org.example.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.example.model.Address;
import org.example.model.AddressDetails;
import org.example.model.Email;
import org.example.model.PhoneNumber;
import org.example.model.ShopException;
import org.example.model.User;
import org.example.repository.Repository;

/** Users, profile and addresses. */
public class UserService {

    private final Repository<User> userRepository;
    private final IdGenerator idGenerator;

    public UserService(Repository<User> userRepository, IdGenerator idGenerator) {
        this.userRepository = userRepository;
        this.idGenerator = idGenerator;
    }

    // used for new users and for users that were changed
    public void saveUser(User user) {
        userRepository.save(user);
    }

    public User findById(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ShopException("User not found."));
    }

    public Optional<User> findByLoginName(String loginName) {
        for (User user : userRepository.findAll()) {
            if (user.hasLoginName(loginName)) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(userRepository.findAll());
    }

    // exceptUserId (can be null) is the user that is editing
    public boolean isEmailTaken(Email email, String exceptUserId) {
        if (email == null) {
            return false;
        }
        for (User user : userRepository.findAll()) {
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
        for (User user : userRepository.findAll()) {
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
        userRepository.save(user);
        return user;
    }

    public List<Address> getAddresses(String userId) {
        return findById(userId).getAddresses();
    }

    public Address addAddress(String userId, AddressDetails details) {
        User user = findById(userId);
        Address address = new Address(idGenerator.nextId("A"), details);
        user.addAddress(address);
        userRepository.save(user);
        return address;
    }

    public void editAddress(String userId, String addressId, AddressDetails details) {
        User user = findById(userId);
        user.findAddress(addressId).updateDetails(details);
        userRepository.save(user);
    }

    public void removeAddress(String userId, String addressId) {
        User user = findById(userId);
        user.removeAddress(addressId);
        userRepository.save(user);
    }

    public void setDefaultAddress(String userId, String addressId) {
        User user = findById(userId);
        user.setDefaultAddress(addressId);
        userRepository.save(user);
    }
}
