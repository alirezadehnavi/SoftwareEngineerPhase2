package org.example.cli;

import java.util.List;
import java.util.Locale;

import org.example.model.Cart;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Payment;
import org.example.model.ShopException;
import org.example.model.User;
import org.example.service.CurrentUserProvider;
import org.example.service.OrderService;
import org.example.service.PaymentService;

/** Checkout, payments and order history of the customer. */
public class OrderMenu {

    private static final String PAY_LATER_HINT =
            "Your order is saved. You can pay it later with \"Pay an unpaid order\".";

    private final ConsoleIO io;
    private final OrderService orderService;
    private final PaymentService paymentService;
    private final CurrentUserProvider currentUserProvider;
    private final CartMenu cartMenu;
    private final ProfileMenu profileMenu;

    public OrderMenu(ConsoleIO io, OrderService orderService, PaymentService paymentService,
            CurrentUserProvider currentUserProvider, CartMenu cartMenu, ProfileMenu profileMenu) {
        this.io = io;
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.currentUserProvider = currentUserProvider;
        this.cartMenu = cartMenu;
        this.profileMenu = profileMenu;
    }

    /** Checkout in 3 steps: cart, address, payment. */
    public void checkout() {
        String userId = currentUserId();
        Cart cart = orderService.startCheckout(userId);
        io.printTitle("Checkout - step 1: your cart");
        cartMenu.printCart(cart);

        io.printTitle("Checkout - step 2: shipping address");
        String addressId = chooseAddressId(currentUserProvider.getCurrentUser());
        Order order = orderService.placeOrder(userId, addressId);

        io.printTitle("Checkout - step 3: payment");
        io.printLine("Order " + order.getId() + " is registered.");
        io.printLine("Final price to pay: " + orderService.getFinalPrice(userId, order.getId()));
        if (!io.readYesNo("Pay now?")) {
            io.printLine(PAY_LATER_HINT);
            return;
        }
        try {
            pay(order.getId());
        } catch (ShopException e) {
            io.printError(e.getMessage());
            io.printLine(PAY_LATER_HINT);
        }
    }

    public void payOrder() {
        io.printTitle("Unpaid orders");
        List<Order> unpaidOrders = orderService.getUnpaidOrders(currentUserId());
        if (unpaidOrders.isEmpty()) {
            io.printLine("  You have no unpaid order.");
            return;
        }
        printOrderList(unpaidOrders);
        pay(io.readId("Order id to pay: "));
    }

    public void viewOrders() {
        io.printTitle("My orders");
        List<Order> orders = orderService.getUserOrders(currentUserId());
        if (orders.isEmpty()) {
            io.printLine("  You have no order yet.");
        }
        printOrderList(orders);
    }

    // shows the orders first so the user can see the ids
    public void viewOrderDetails() {
        io.printTitle("Order details");
        List<Order> orders = orderService.getUserOrders(currentUserId());
        if (orders.isEmpty()) {
            io.printLine("  You have no order yet.");
            return;
        }
        printOrderList(orders);
        Order order = orderService.getOrderDetails(currentUserId(), io.readId("Order id: "));
        printOrder(order);
    }

    // also used by the admin menu
    public void printOrder(Order order) {
        io.printTitle("Order " + order.getId());
        io.printLine("Status:  " + order.getStatus());
        io.printLine("Date:    " + order.getCreatedAt().toLocalDate());
        io.printLine("Address: " + order.getShippingAddress());
        for (OrderItem item : order.getItems()) {
            io.printLine(String.format(Locale.ROOT, "  %-26s %s x %d = %s", item.productName(),
                    item.unitPrice(), item.quantity().value(), item.subtotal()));
        }
        io.printLine("Total:   " + order.getTotalPrice());
        for (Payment payment : order.getPayments()) {
            String result = switch (payment.getStatus()) {
                case SUCCESSFUL -> "tracking code " + payment.getTrackingCode();
                case FAILED -> payment.getFailureReason();
                case PENDING -> "waiting for the bank";
            };
            io.printLine("Payment: " + payment.getStatus() + " - " + result);
        }
    }

    // one line for each order and the products of that order under it
    private void printOrderList(List<Order> orders) {
        for (Order order : orders) {
            io.printLine(String.format(Locale.ROOT, "  %-4s %-16s %18s  %s", order.getId(),
                    order.getStatus(), order.getTotalPrice(), order.getCreatedAt().toLocalDate()));
            for (OrderItem item : order.getItems()) {
                io.printLine(String.format(Locale.ROOT, "       %d x %s",
                        item.quantity().value(), item.productName()));
            }
        }
    }

    // if the user has no address yet, we ask for one first
    private String chooseAddressId(User user) {
        if (user.getAddresses().isEmpty()) {
            io.printLine("You have no address yet. Please add one.");
            profileMenu.addAddress();
        }
        profileMenu.printAddresses(user.getAddresses());
        String defaultId = user.getDefaultAddress().getId();
        return io.readValid("Address id (Enter = " + defaultId + "): ", text -> {
            String addressId = text.isEmpty() ? defaultId : text.toUpperCase(Locale.ROOT);
            return user.findAddress(addressId).getId();
        });
    }

    private void pay(String orderId) {
        // check the order before asking for the card
        orderService.getPayableOrder(currentUserId(), orderId);
        String cardNumber = io.readLine("Card number (16 digits): ");
        Payment payment = paymentService.payOrder(currentUserId(), orderId, cardNumber);
        if (payment.isSuccessful()) {
            io.printLine("Payment was successful. Paid: " + payment.getAmount()
                    + "  Tracking code: " + payment.getTrackingCode());
        } else {
            io.printError("Payment failed: " + payment.getFailureReason());
            io.printLine(PAY_LATER_HINT);
        }
    }

    private String currentUserId() {
        return currentUserProvider.getCurrentUser().getId();
    }
}
