package org.example.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.example.model.BankCard;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Payment;
import org.example.model.ShopException;

/** Pays orders through the gateway. */
public class PaymentService {

    private final Map<String, Payment> payments = new LinkedHashMap<>();
    private final IdGenerator idGenerator;
    private final OrderService orderService;
    private final ProductService productService;
    private final PaymentGateway paymentGateway;

    public PaymentService(IdGenerator idGenerator, OrderService orderService,
            ProductService productService, PaymentGateway paymentGateway) {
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
        payments.put(payment.getId(), payment);
        order.addPayment(payment);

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
            payment.markFailed(response.message());
            return;
        }
        if (!response.paidAmount().equals(order.getTotalPrice())) {
            payment.markFailed("Paid amount does not match the order total.");
            return;
        }
        if (hasSuccessfulPayment(order)) {
            throw new ShopException("This order is already paid.");
        }
        payment.markSuccessful(response.trackingCode());
        order.markAsPaid();
        recordSales(order);
    }

    public List<Payment> getPayments(String orderId) {
        List<Payment> result = new ArrayList<>();
        for (Payment payment : payments.values()) {
            if (payment.getOrderId().equals(orderId)) {
                result.add(payment);
            }
        }
        return result;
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
            productService.findById(item.productId()).recordSale(item.quantity().value());
        }
    }
}
