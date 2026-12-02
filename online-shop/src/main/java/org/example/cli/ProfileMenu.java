package org.example.cli;

import java.util.List;

import org.example.model.Address;
import org.example.model.AddressDetails;
import org.example.model.PhoneNumber;
import org.example.model.User;
import org.example.service.CurrentUserProvider;
import org.example.service.UserService;

/** Profile and addresses menu. */
public class ProfileMenu {

    private final ConsoleIO io;
    private final CurrentUserProvider currentUserProvider;
    private final UserService userService;

    public ProfileMenu(ConsoleIO io, CurrentUserProvider currentUserProvider,
            UserService userService) {
        this.io = io;
        this.currentUserProvider = currentUserProvider;
        this.userService = userService;
    }

    public void show() {
        io.printTitle("My profile");
        io.printLine("1. View profile");
        io.printLine("2. Edit profile");
        io.printLine("3. Add address");
        io.printLine("4. Edit address");
        io.printLine("5. Remove address");
        io.printLine("6. Set default address");
        io.printLine("0. Back");
        switch (io.readLine("> ")) {
            case "1" -> viewProfile();
            case "2" -> editProfile();
            case "3" -> addAddress();
            case "4" -> editAddress();
            case "5" -> removeAddress();
            case "6" -> setDefaultAddress();
            default -> {
                // back to main menu
            }
        }
    }

    public void viewProfile() {
        User user = currentUser();
        io.printTitle("Profile");
        io.printLine("Name:   " + user.getFullName());
        io.printLine("Email:  " + valueOrDash(user.getEmail()));
        io.printLine("Mobile: " + valueOrDash(user.getPhone()));
        io.printLine("Addresses:");
        printAddresses(user.getAddresses());
    }

    public void editProfile() {
        User user = currentUser();
        io.printTitle("Edit profile");
        io.printLine("Press Enter to keep the current value.");
        String fullName = io.readOrKeep("Full name", user.getFullName());
        String email = io.readOrKeep("Email", valueOrEmpty(user.getEmail()));
        String phone = io.readOrKeep("Mobile", valueOrEmpty(user.getPhone()));
        userService.updateProfile(user.getId(), fullName, email, phone);
        io.printLine("Profile updated.");
    }

    public void addAddress() {
        io.printTitle("New address");
        AddressDetails details = readAddressDetails();
        Address address = userService.addAddress(currentUser().getId(), details);
        if (address.isDefaultAddress()) {
            io.printLine("This is your default address.");
        } else if (io.readYesNo("Make it the default address?")) {
            userService.setDefaultAddress(currentUser().getId(), address.getId());
        }
        io.printLine("Address saved.");
    }

    public void editAddress() {
        if (!showAddresses()) {
            return;
        }
        String addressId = io.readId("Address id: ");
        currentUser().findAddress(addressId);
        AddressDetails details = readAddressDetails();
        userService.editAddress(currentUser().getId(), addressId, details);
        io.printLine("Address updated.");
    }

    public void removeAddress() {
        if (!showAddresses()) {
            return;
        }
        String addressId = io.readId("Address id: ");
        userService.removeAddress(currentUser().getId(), addressId);
        io.printLine("Address removed.");
    }

    public void setDefaultAddress() {
        if (!showAddresses()) {
            return;
        }
        String addressId = io.readId("Address id: ");
        userService.setDefaultAddress(currentUser().getId(), addressId);
        io.printLine("Default address changed.");
    }

    // also used in checkout
    public void printAddresses(List<Address> addresses) {
        if (addresses.isEmpty()) {
            io.printLine("  (no address)");
            return;
        }
        for (Address address : addresses) {
            String mark = address.isDefaultAddress() ? " [default]" : "";
            io.printLine("  " + address.getId() + mark + " - " + address.getDetails());
        }
    }

    // if one field is wrong, only that field is asked again
    private AddressDetails readAddressDetails() {
        String title = io.readRequired("Title (e.g. Home): ");
        String receiverName = io.readRequired("Receiver name: ");
        PhoneNumber phone = io.readValid("Receiver phone: ", PhoneNumber::new);
        String country = io.readRequired("Country: ");
        String city = io.readRequired("City: ");
        String addressLine = io.readRequired("Address: ");
        // postal code is checked by AddressDetails
        return io.readValid("Postal code (10 digits): ", postalCode -> new AddressDetails(
                title, receiverName, phone, country, city, addressLine, postalCode));
    }

    // prints the addresses, returns false if there are none
    private boolean showAddresses() {
        List<Address> addresses = currentUser().getAddresses();
        printAddresses(addresses);
        return !addresses.isEmpty();
    }

    private User currentUser() {
        return currentUserProvider.getCurrentUser();
    }

    private static String valueOrDash(Object value) {
        return value == null ? "-" : value.toString();
    }

    private static String valueOrEmpty(Object value) {
        return value == null ? "" : value.toString();
    }
}
