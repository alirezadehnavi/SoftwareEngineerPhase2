package org.example.cli;

import java.util.List;
import java.util.Locale;

import org.example.model.InventoryChange;
import org.example.model.Money;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Product;
import org.example.model.ProductDetails;
import org.example.model.ShopException;
import org.example.model.User;
import org.example.service.CategoryService;
import org.example.service.CurrentUserProvider;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.ProductService;

/** Admin panel. */
public class AdminMenu {

    private final ConsoleIO io;
    private final CurrentUserProvider currentUserProvider;
    private final ProductService productService;
    private final CategoryService categoryService;
    private final InventoryService inventoryService;
    private final OrderService orderService;
    private final ProductMenu productMenu;
    private final OrderMenu orderMenu;

    public AdminMenu(ConsoleIO io, CurrentUserProvider currentUserProvider,
            ProductService productService, CategoryService categoryService,
            InventoryService inventoryService, OrderService orderService,
            ProductMenu productMenu, OrderMenu orderMenu) {
        this.io = io;
        this.currentUserProvider = currentUserProvider;
        this.productService = productService;
        this.categoryService = categoryService;
        this.inventoryService = inventoryService;
        this.orderService = orderService;
        this.productMenu = productMenu;
        this.orderMenu = orderMenu;
    }

    public void createCategory() {
        String name = io.readLine("Category name: ");
        categoryService.createCategory(admin(), name);
        io.printLine("Category created.");
    }

    public void createProduct() {
        io.printTitle("New product");
        String name = io.readRequired("Name: ");
        String description = io.readLine("Description: ");
        String brand = io.readLine("Brand: ");
        ProductDetails details = readDetailsWithPrice(name, description, brand,
                "Price (Toman): ", "");
        String categoryId = readCategoryId("Category id: ", "");
        int stock = io.readInt("Stock: ");
        Product product = productService.createProduct(admin(), details, categoryId, stock);
        product.addImage(io.readLine("Image URL (optional): "));
        io.printLine("Product " + product.getId() + " created.");
    }

    public void editProduct() {
        Product product = productService.findById(io.readId("Product id: "));
        ProductDetails current = product.getDetails();
        io.printLine("Press Enter to keep the current value.");
        String name = io.readOrKeep("Name", current.name());
        String description = io.readOrKeep("Description", current.description());
        String brand = io.readOrKeep("Brand", current.brand());
        String currentPrice = String.valueOf(current.price().amount());
        ProductDetails details = readDetailsWithPrice(name, description, brand,
                "Price (Toman) [" + currentPrice + "]: ", currentPrice);
        String currentCategory = product.getCategory().getId();
        String categoryId = readCategoryId("Category id [" + currentCategory + "]: ",
                currentCategory);
        productService.editProduct(admin(), product.getId(), details, categoryId);
        io.printLine("Product updated.");
    }

    public void deactivateProduct() {
        String productId = io.readId("Product id: ");
        productService.deactivateProduct(admin(), productId);
        io.printLine("Product deactivated. Old orders are not changed.");
    }

    public void viewInventory() {
        io.printTitle("Inventory");
        for (Product product : inventoryService.getInventory(admin())) {
            String state = product.isActive() ? "active" : "inactive";
            io.printLine(String.format(Locale.ROOT, "  %-4s %-28s stock: %-5d sold: %-5d %s",
                    product.getId(), product.getName(), product.getStock(),
                    product.getSoldCount(), state));
        }
    }

    public void changeStock() {
        String productId = io.readId("Product id: ");
        int change = io.readInt("Change (+ to add, - to remove): ");
        InventoryChange record = inventoryService.changeStock(admin(), productId, change);
        io.printLine("New stock: " + record.stockAfter());
    }

    public void viewStockHistory() {
        String productId = io.readId("Product id: ");
        List<InventoryChange> history = inventoryService.getChangeHistory(admin(), productId);
        if (history.isEmpty()) {
            io.printLine("  No change yet.");
        }
        for (InventoryChange change : history) {
            io.printLine(String.format(Locale.ROOT, "  %s  %+d  -> %d  by %s",
                    change.changedAt().toLocalDate(), change.quantityChange(),
                    change.stockAfter(), change.changedBy()));
        }
    }

    public void manageOrders() {
        io.printTitle("All orders");
        OrderStatus status = readStatusOrNull();
        List<Order> orders = orderService.getAllOrders(admin(), status);
        if (orders.isEmpty()) {
            io.printLine("  No order.");
        }
        for (Order order : orders) {
            io.printLine(String.format(Locale.ROOT, "  %-4s customer: %-4s %-16s %18s",
                    order.getId(), order.getCustomerId(), order.getStatus(),
                    order.getTotalPrice()));
        }
        String orderId = io.readId("Order id for details (Enter = back): ");
        if (!orderId.isEmpty()) {
            orderMenu.printOrder(orderService.findById(orderId));
        }
    }

    public void changeOrderStatus() {
        String orderId = io.readId("Order id: ");
        io.printLine("New status: SHIPPED, DELIVERED or CANCELLED");
        OrderStatus newStatus = parseStatus(io.readLine("> "));
        orderService.changeOrderStatus(admin(), orderId, newStatus);
        io.printLine("Order status changed.");
    }

    // asks for the price until ProductDetails accepts it
    private ProductDetails readDetailsWithPrice(String name, String description, String brand,
            String prompt, String defaultPrice) {
        return io.readValid(prompt, text -> new ProductDetails(name, description,
                new Money(parseAmount(text.isEmpty() ? defaultPrice : text)), brand));
    }

    private String readCategoryId(String prompt, String defaultId) {
        productMenu.viewCategories();
        return io.readValid(prompt, text -> categoryService.findActiveCategory(
                text.isEmpty() ? defaultId : text.toUpperCase(Locale.ROOT)).getId());
    }

    private static long parseAmount(String text) {
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            throw new ShopException("Please enter a number.");
        }
    }

    private OrderStatus readStatusOrNull() {
        io.printLine("Filter by status (PENDING_PAYMENT, PAID, SHIPPED, DELIVERED, "
                + "CANCELLED) or Enter for all:");
        String text = io.readLine("> ");
        return text.isEmpty() ? null : parseStatus(text);
    }

    private static OrderStatus parseStatus(String text) {
        try {
            return OrderStatus.valueOf(text.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ShopException("Unknown status: " + text);
        }
    }

    private User admin() {
        return currentUserProvider.getCurrentUser();
    }
}
