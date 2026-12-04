package org.example.cli;

import org.example.model.ShopException;
import org.example.service.CurrentUserProvider;

/** Main loop. Shows the guest, customer or admin menu. */
public class ShopCli {

    private final ConsoleIO io;
    private final CurrentUserProvider currentUserProvider;
    private final AuthMenu authMenu;
    private final ProfileMenu profileMenu;
    private final ProductMenu productMenu;
    private final CartMenu cartMenu;
    private final OrderMenu orderMenu;
    private final AdminMenu adminMenu;
    private boolean running;

    public ShopCli(ConsoleIO io, CurrentUserProvider currentUserProvider, AuthMenu authMenu,
            ProfileMenu profileMenu, ProductMenu productMenu, CartMenu cartMenu,
            OrderMenu orderMenu, AdminMenu adminMenu) {
        this.io = io;
        this.currentUserProvider = currentUserProvider;
        this.authMenu = authMenu;
        this.profileMenu = profileMenu;
        this.productMenu = productMenu;
        this.cartMenu = cartMenu;
        this.orderMenu = orderMenu;
        this.adminMenu = adminMenu;
    }

    public void start() {
        io.printLine("Welcome to the online shop!");
        running = true;
        while (running && io.hasMoreInput()) {
            try {
                showMenuForCurrentUser();
            } catch (ShopException e) {
                io.printError(e.getMessage());
            } catch (RuntimeException e) {
                // should not happen, but don't close the app (all data is in memory)
                io.printError("Unexpected error: " + e);
            }
        }
        io.printLine("Bye!");
    }

    private void showMenuForCurrentUser() {
        if (!currentUserProvider.isLoggedIn()) {
            showGuestMenu();
        } else if (currentUserProvider.getCurrentUser().isAdmin()) {
            showAdminMenu();
        } else {
            showCustomerMenu();
        }
    }

    private void showGuestMenu() {
        io.printTitle("Main menu");
        io.printLine("1. Login");
        io.printLine("2. Register");
        io.printLine("3. Forgot password");
        io.printLine("4. Browse products");
        io.printLine("0. Exit");
        switch (io.readLine("> ")) {
            case "1" -> authMenu.login();
            case "2" -> authMenu.register();
            case "3" -> authMenu.forgotPassword();
            case "4" -> productMenu.show();
            case "0" -> running = false;
            default -> io.printError("Unknown option.");
        }
    }

    private void showCustomerMenu() {
        io.printTitle("Main menu (" + currentUserProvider.getCurrentUser().getFullName() + ")");
        io.printLine("1. Products");
        io.printLine("2. My cart");
        io.printLine("3. Checkout and pay");
        io.printLine("4. My orders");
        io.printLine("5. Order details");
        io.printLine("6. Pay an unpaid order");
        io.printLine("7. My profile");
        io.printLine("8. Logout");
        io.printLine("0. Exit");
        switch (io.readLine("> ")) {
            case "1" -> productMenu.show();
            case "2" -> cartMenu.show();
            case "3" -> orderMenu.checkout();
            case "4" -> orderMenu.viewOrders();
            case "5" -> orderMenu.viewOrderDetails();
            case "6" -> orderMenu.payOrder();
            case "7" -> profileMenu.show();
            case "8" -> authMenu.logout();
            case "0" -> running = false;
            default -> io.printError("Unknown option.");
        }
    }

    private void showAdminMenu() {
        io.printTitle("Admin panel");
        io.printLine("1. Create category");
        io.printLine("2. Create product");
        io.printLine("3. Edit product");
        io.printLine("4. Deactivate product");
        io.printLine("5. Inventory");
        io.printLine("6. Change stock");
        io.printLine("7. Stock history");
        io.printLine("8. Orders");
        io.printLine("9. Change order status");
        io.printLine("10. Logout");
        io.printLine("0. Exit");
        switch (io.readLine("> ")) {
            case "1" -> adminMenu.createCategory();
            case "2" -> adminMenu.createProduct();
            case "3" -> adminMenu.editProduct();
            case "4" -> adminMenu.deactivateProduct();
            case "5" -> adminMenu.viewInventory();
            case "6" -> adminMenu.changeStock();
            case "7" -> adminMenu.viewStockHistory();
            case "8" -> adminMenu.manageOrders();
            case "9" -> adminMenu.changeOrderStatus();
            case "10" -> authMenu.logout();
            case "0" -> running = false;
            default -> io.printError("Unknown option.");
        }
    }
}
