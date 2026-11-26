package org.example.model;

public class Address {

    private final String id;
    private AddressDetails details;
    private boolean defaultAddress;

    public Address(String id, AddressDetails details) {
        this.id = id;
        this.details = details;
        this.defaultAddress = false;
    }

    public String getId() {
        return id;
    }

    public AddressDetails getDetails() {
        return details;
    }

    public boolean isDefaultAddress() {
        return defaultAddress;
    }

    public void updateDetails(AddressDetails newDetails) {
        this.details = newDetails;
    }

    public void markAsDefault() {
        this.defaultAddress = true;
    }

    public void unmarkAsDefault() {
        this.defaultAddress = false;
    }
}
