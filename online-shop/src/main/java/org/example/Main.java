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
import org.example.model.Cart;
import org.example.model.Category;
import org.example.model.InventoryChange;
import org.example.model.Money;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.Product;
import org.example.model.ProductDetails;
import org.example.model.User;
import org.example.repository.InMemoryRepository;
import org.example.repository.Repository;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.FakePaymentGateway;
import org.example.service.IdGenerator;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.PasswordEncoder;
import org.example.service.PasswordResetService;
import org.example.service.PaymentService;
import org.example.service.ProductCatalogService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.SessionService;
import org.example.service.Sha256PasswordEncoder;
import org.example.service.UserService;

/** Starts the online shop (terminal version). All objects are created and connected here. */
public class Main {

    public static void main(String[] args) {
        // services, each one gets its own in-memory repository
        IdGenerator idGenerator = new IdGenerator();
        PasswordEncoder passwordEncoder = new Sha256PasswordEncoder();

        UserService userService =
                new UserService(new InMemoryRepository<>(User::getId), idGenerator);
        SessionService sessionService = new SessionService();
        AuthService authService =
                new AuthService(userService, passwordEncoder, idGenerator, sessionService);
        PasswordResetService passwordResetService =
                new PasswordResetService(userService, passwordEncoder);
        CategoryService categoryService =
                new CategoryService(new InMemoryRepository<>(Category::getId), idGenerator);
        Repository<Product> productRepository = new InMemoryRepository<>(Product::getId);
        ProductService productService =
                new ProductService(productRepository, idGenerator, categoryService);
        ProductCatalogService productCatalogService =
                new ProductCatalogService(productRepository, categoryService);
        InventoryService inventoryService = new InventoryService(
                new InMemoryRepository<>(InventoryChange::id), productService, idGenerator);
        CartService cartService =
                new CartService(new InMemoryRepository<>(Cart::getOwnerId), productService);
        OrderService orderService = new OrderService(new InMemoryRepository<>(Order::getId),
                idGenerator, cartService, userService, productService);
        PaymentService paymentService = new PaymentService(
                new InMemoryRepository<>(Payment::getId), idGenerator, orderService,
                productService, new FakePaymentGateway());
        ReviewService reviewService =
                new ReviewService(idGenerator, productService, orderService, userService);

        addSampleData(authService, categoryService, productService);

        // menus
        ConsoleIO io = new ConsoleIO(new Scanner(System.in), System.out);
        AuthMenu authMenu = new AuthMenu(io, authService, passwordResetService, sessionService);
        ProfileMenu profileMenu = new ProfileMenu(io, sessionService, userService);
        ProductMenu productMenu = new ProductMenu(io, productCatalogService, categoryService,
                reviewService, sessionService);
        CartMenu cartMenu = new CartMenu(io, cartService, sessionService);
        OrderMenu orderMenu = new OrderMenu(io, orderService, paymentService, sessionService,
                cartMenu, profileMenu);
        AdminMenu adminMenu = new AdminMenu(io, sessionService, productService, categoryService,
                inventoryService, orderService, productMenu, orderMenu);

        new ShopCli(io, sessionService, authMenu, profileMenu, productMenu, cartMenu,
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
