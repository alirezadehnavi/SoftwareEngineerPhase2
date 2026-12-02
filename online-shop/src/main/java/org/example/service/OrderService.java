package org.example.service;

import java.util.ArrayList;
import java.util.List;

import org.example.model.Address;
import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.model.Money;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.OrderStatus;
import org.example.model.Product;
import org.example.model.ShopException;
import org.example.model.User;
import org.example.repository.Repository;

/** Checkout and orders. */
public class OrderService {

    private final Repository<Order> orderRepository;
    private final IdGenerator idGenerator;
    private final CartService cartService;
    private final UserService userService;
    private final ProductService productService;

    public OrderService(Repository<Order> orderRepository, IdGenerator idGenerator,
            CartService cartService, UserService userService, ProductService productService) {
        this.orderRepository = orderRepository;
        this.idGenerator = idGenerator;
        this.cartService = cartService;
        this.userService = userService;
        this.productService = productService;
    }

    // cart must not be empty and every product must be active with enough stock
    public Cart startCheckout(String userId) {
        Cart cart = cartService.getCart(userId);
        if (cart.isEmpty()) {
            throw new ShopException("Your cart is empty.");
        }
        for (CartItem item : cart.getItems()) {
            Product product = item.getProduct();
            if (!product.isAvailable() || !product.hasEnoughStock(item.getQuantity().value())) {
                throw new ShopException(product.getName()
                        + " is not available in this quantity anymore.");
            }
        }
        return cart;
    }

    /**
     * MODIFIES: cart of the user, stock of the products
     * EFFECTS: creates an order waiting for payment with the chosen address,
     *     reserves the stock and empties the cart.
     */
    public Order placeOrder(String userId, String addressId) {
        Cart cart = startCheckout(userId);
        Address address = userService.findById(userId).findAddress(addressId);

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem item : cart.getItems()) {
            Product product = item.getProduct();
            orderItems.add(new OrderItem(product.getId(), product.getName(),
                    product.getPrice(), item.getQuantity()));
        }
        Order order = new Order(idGenerator.nextId("O"), userId, orderItems,
                address.getDetails());

        reserveStock(orderItems);
        orderRepository.save(order);
        cartService.clearCart(userId);
        return order;
    }

    // used by the payment service after it changes an order
    public void saveOrder(Order order) {
        orderRepository.save(order);
    }

    public Money getFinalPrice(String userId, String orderId) {
        return getOrderDetails(userId, orderId).getTotalPrice();
    }

    // newest first
    public List<Order> getUserOrders(String userId) {
        List<Order> result = new ArrayList<>();
        for (Order order : orderRepository.findAll()) {
            if (order.belongsTo(userId)) {
                result.add(0, order);
            }
        }
        return result;
    }

    public List<Order> getUnpaidOrders(String userId) {
        List<Order> result = new ArrayList<>();
        for (Order order : getUserOrders(userId)) {
            if (order.isPayable()) {
                result.add(order);
            }
        }
        return result;
    }

    public Order getOrderDetails(String userId, String orderId) {
        Order order = findById(orderId);
        if (!order.belongsTo(userId)) {
            throw new ShopException("Order not found.");
        }
        return order;
    }

    public Order getPayableOrder(String userId, String orderId) {
        Order order = getOrderDetails(userId, orderId);
        if (!order.isPayable()) {
            throw new ShopException("Order " + order.getId() + " cannot be paid because it is "
                    + order.getStatus() + ".");
        }
        return order;
    }

    // status == null means all orders
    public List<Order> getAllOrders(User admin, OrderStatus status) {
        AccessPolicy.requireAdmin(admin);
        List<Order> result = new ArrayList<>();
        for (Order order : orderRepository.findAll()) {
            if (status == null || order.getStatus() == status) {
                result.add(order);
            }
        }
        return result;
    }

    public void changeOrderStatus(User admin, String orderId, OrderStatus newStatus) {
        AccessPolicy.requireAdmin(admin);
        Order order = findById(orderId);
        order.changeStatus(newStatus);
        orderRepository.save(order);
        if (newStatus == OrderStatus.CANCELLED) {
            releaseStock(order.getItems());
        }
    }

    public Order findById(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ShopException("Order not found."));
    }

    // true if the user has a paid order with this product
    public boolean hasPurchased(String userId, String productId) {
        for (Order order : orderRepository.findAll()) {
            if (order.belongsTo(userId) && order.isPaid() && order.containsProduct(productId)) {
                return true;
            }
        }
        return false;
    }

    private void reserveStock(List<OrderItem> orderItems) {
        for (OrderItem item : orderItems) {
            Product product = productService.findById(item.productId());
            product.decreaseStock(item.quantity().value());
            productService.saveProduct(product);
        }
    }

    private void releaseStock(List<OrderItem> orderItems) {
        for (OrderItem item : orderItems) {
            Product product = productService.findById(item.productId());
            product.increaseStock(item.quantity().value());
            productService.saveProduct(product);
        }
    }
}
