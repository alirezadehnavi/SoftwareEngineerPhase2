package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** A user of the shop, customer or admin. */
public class User {

    private final String id;
    private String fullName;
    private Email email;
    private PhoneNumber phone;
    private String passwordHash;
    private final UserRole role;
    private boolean active;
    private final LocalDateTime createdAt;
    private final List<Address> addresses;

    /**
     * REQUIRES: email or phone is not null
     * EFFECTS: creates an active user with no address.
     */
    public User(String id, String fullName, Email email, PhoneNumber phone,
            String passwordHash, UserRole role) {
        if (fullName == null || fullName.isBlank()) {
            throw new ShopException("Full name cannot be empty.");
        }
        if (email == null && phone == null) {
            throw new ShopException("Email or phone number is required.");
        }
        this.id = id;
        this.fullName = fullName.trim();
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.addresses = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public Email getEmail() {
        return email;
    }

    public PhoneNumber getPhone() {
        return phone;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<Address> getAddresses() {
        return List.copyOf(addresses);
    }

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    public Address getDefaultAddress() {
        for (Address address : addresses) {
            if (address.isDefaultAddress()) {
                return address;
            }
        }
        return null;
    }

    // login name can be the email or the phone number
    public boolean hasLoginName(String loginName) {
        boolean sameEmail = email != null && email.value().equalsIgnoreCase(loginName);
        boolean samePhone = phone != null && phone.value().equals(loginName);
        return sameEmail || samePhone;
    }

    // only the first name is shown under reviews
    public String getDisplayName() {
        return fullName.split("\\s+")[0];
    }

    public void updateProfile(String newFullName, Email newEmail, PhoneNumber newPhone) {
        if (newFullName == null || newFullName.isBlank()) {
            throw new ShopException("Full name cannot be empty.");
        }
        if (newEmail == null && newPhone == null) {
            throw new ShopException("Email or phone number is required.");
        }
        this.fullName = newFullName.trim();
        this.email = newEmail;
        this.phone = newPhone;
    }

    public void changePassword(String newPasswordHash) {
        this.passwordHash = newPasswordHash;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    /**
     * MODIFIES: this
     * EFFECTS: adds the address. The first address becomes the default one.
     */
    public void addAddress(Address address) {
        addresses.add(address);
        if (addresses.size() == 1) {
            address.markAsDefault();
        }
    }

    public void removeAddress(String addressId) {
        Address address = findAddress(addressId);
        addresses.remove(address);
        if (address.isDefaultAddress() && !addresses.isEmpty()) {
            addresses.get(0).markAsDefault();
        }
    }

    public void setDefaultAddress(String addressId) {
        Address newDefault = findAddress(addressId);
        for (Address address : addresses) {
            address.unmarkAsDefault();
        }
        newDefault.markAsDefault();
    }

    public Address findAddress(String addressId) {
        for (Address address : addresses) {
            if (address.getId().equals(addressId)) {
                return address;
            }
        }
        throw new ShopException("Address not found.");
    }
}
