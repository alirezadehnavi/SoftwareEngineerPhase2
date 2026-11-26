package org.example;

import java.util.Scanner;

import org.example.cli.AdminMenu;
import org.example.cli.AuthMenu;
import org.example.cli.CartMenu;
import org.example.cli.ConsoleIO;
import org.example.cli.OrderMenu;
import org.example.cli.ProductMenu;
import org.example.cli.ProfileMenu;
import org.example.cli.ShopCli;
import org.example.model.Category;
import org.example.model.Money;
import org.example.model.ProductDetails;
import org.example.model.User;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.FakePaymentGateway;
import org.example.service.IdGenerator;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.PasswordEncoder;
import org.example.service.PaymentService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.UserService;

/** Starts the online shop (terminal version). */
public class Main {

    public static void main(String[] args) {
        // services
        IdGenerator idGenerator = new IdGenerator();
        PasswordEncoder passwordEncoder = new PasswordEncoder();

        UserService userService = new UserService(idGenerator);
        AuthService authService = new AuthService(userService, passwordEncoder, idGenerator);
        CategoryService categoryService = new CategoryService(idGenerator);
        ProductService productService = new ProductService(idGenerator, categoryService);
        InventoryService inventoryService = new InventoryService(productService, idGenerator);
        CartService cartService = new CartService(productService);
        OrderService orderService =
                new OrderService(idGenerator, cartService, userService, productService);
        PaymentService paymentService = new PaymentService(idGenerator, orderService,
                productService, new FakePaymentGateway());
        ReviewService reviewService =
                new ReviewService(idGenerator, productService, orderService, userService);

        addSampleData(authService, categoryService, productService);

        // menus
        ConsoleIO io = new ConsoleIO(new Scanner(System.in), System.out);
        AuthMenu authMenu = new AuthMenu(io, authService);
        ProfileMenu profileMenu = new ProfileMenu(io, authService, userService);
        ProductMenu productMenu = new ProductMenu(io, productService, categoryService,
                reviewService, authService);
        CartMenu cartMenu = new CartMenu(io, cartService, authService);
        OrderMenu orderMenu = new OrderMenu(io, orderService, paymentService, authService,
                cartMenu, profileMenu);
        AdminMenu adminMenu = new AdminMenu(io, authService, productService, categoryService,
                inventoryService, orderService, productMenu, orderMenu);

        new ShopCli(io, authService, authMenu, profileMenu, productMenu, cartMenu,
                orderMenu, adminMenu).start();
    }

    private static void addSampleData(AuthService authService,
            CategoryService categoryService, ProductService productService) {
        User admin = authService.createAdmin("Shop Admin", "admin@shop.com", "admin123");
        authService.register("Sara Ahmadi", "sara@gmail.com", "09121112233", "sara1234");

        Category laptop = categoryService.createCategory(admin, "Laptop");
        Category mobile = categoryService.createCategory(admin, "Mobile");
        Category headphone = categoryService.createCategory(admin, "Headphone");

        productService.createProduct(admin, new ProductDetails("Asus ZenBook 14",
                "14 inch, 16GB RAM, 512GB SSD", new Money(65_000_000), "Asus"),
                laptop.getId(), 5);
        productService.createProduct(admin, new ProductDetails("Lenovo IdeaPad 3",
                "15.6 inch, 8GB RAM", new Money(38_500_000), "Lenovo"), laptop.getId(), 8);
        productService.createProduct(admin, new ProductDetails("Samsung Galaxy A55",
                "256GB, 8GB RAM", new Money(27_900_000), "Samsung"), mobile.getId(), 12);
        productService.createProduct(admin, new ProductDetails("Xiaomi Redmi Note 13",
                "128GB, 6GB RAM", new Money(14_200_000), "Xiaomi"), mobile.getId(), 0);
        productService.createProduct(admin, new ProductDetails("Sony WH-1000XM5",
                "Wireless noise cancelling headphone", new Money(21_000_000), "Sony"),
                headphone.getId(), 4);
    }
}
