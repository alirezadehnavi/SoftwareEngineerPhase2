package org.example.service;

import java.util.ArrayList;
import java.util.List;

import org.example.model.BankCard;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Payment;
import org.example.model.Product;
import org.example.model.ShopException;
import org.example.repository.Repository;

/** Pays orders through the gateway. */
public class PaymentService {

    private final Repository<Payment> paymentRepository;
    private final IdGenerator idGenerator;
    private final OrderService orderService;
    private final ProductService productService;
    private final PaymentGateway paymentGateway;

    public PaymentService(Repository<Payment> paymentRepository, IdGenerator idGenerator,
            OrderService orderService, ProductService productService,
            PaymentGateway paymentGateway) {
        this.paymentRepository = paymentRepository;
        this.idGenerator = idGenerator;
        this.orderService = orderService;
        this.productService = productService;
        this.paymentGateway = paymentGateway;
    }

    /**
     * The amount always comes from the order. A failed payment can be tried
     * again while the order is not paid.
     */
    public Payment payOrder(String userId, String orderId, String cardNumber) {
        BankCard card = new BankCard(cardNumber);
        Order order = orderService.getPayableOrder(userId, orderId);
        Payment payment = new Payment(idGenerator.nextId("PAY"), orderId,
                order.getTotalPrice());
        paymentRepository.save(payment);
        order.addPayment(payment);
        orderService.saveOrder(order);

        GatewayResponse response = paymentGateway.pay(orderId, payment.getAmount(), card);
        confirmPayment(payment, response);
        return payment;
    }

    /**
     * MODIFIES: payment, its order, sold count of the products
     * EFFECTS: if the gateway confirmed the full amount, the payment becomes
     *     successful and the order paid; otherwise the payment is failed.
     *     An order is never paid twice.
     */
    public void confirmPayment(Payment payment, GatewayResponse response) {
        Order order = orderService.findById(payment.getOrderId());
        if (!response.successful()) {
            markFailed(payment, response.message());
            return;
        }
        if (!response.paidAmount().equals(order.getTotalPrice())) {
            markFailed(payment, "Paid amount does not match the order total.");
            return;
        }
        if (hasSuccessfulPayment(order)) {
            throw new ShopException("This order is already paid.");
        }
        payment.markSuccessful(response.trackingCode());
        paymentRepository.save(payment);
        order.markAsPaid();
        orderService.saveOrder(order);
        recordSales(order);
    }

    public List<Payment> getPayments(String orderId) {
        List<Payment> result = new ArrayList<>();
        for (Payment payment : paymentRepository.findAll()) {
            if (payment.getOrderId().equals(orderId)) {
                result.add(payment);
            }
        }
        return result;
    }

    private void markFailed(Payment payment, String reason) {
        payment.markFailed(reason);
        paymentRepository.save(payment);
    }

    private boolean hasSuccessfulPayment(Order order) {
        for (Payment payment : order.getPayments()) {
            if (payment.isSuccessful()) {
                return true;
            }
        }
        return false;
    }

    private void recordSales(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = productService.findById(item.productId());
            product.recordSale(item.quantity().value());
            productService.saveProduct(product);
        }
    }
}
