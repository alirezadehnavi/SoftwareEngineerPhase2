package org.example.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.example.model.InventoryChange;
import org.example.model.Product;
import org.example.model.ShopException;
import org.example.model.User;
import org.example.repository.Repository;

/** Stock changes by the admin. Every change is logged. */
public class InventoryService {

    private final Repository<InventoryChange> changeRepository;
    private final ProductService productService;
    private final IdGenerator idGenerator;

    public InventoryService(Repository<InventoryChange> changeRepository,
            ProductService productService, IdGenerator idGenerator) {
        this.changeRepository = changeRepository;
        this.productService = productService;
        this.idGenerator = idGenerator;
    }

    public List<Product> getInventory(User admin) {
        AccessPolicy.requireAdmin(admin);
        return productService.getAllProducts();
    }

    // positive change adds stock, negative removes it
    public InventoryChange changeStock(User admin, String productId, int quantityChange) {
        AccessPolicy.requireAdmin(admin);
        if (quantityChange == 0) {
            throw new ShopException("Change amount cannot be zero.");
        }
        if (Math.abs((long) quantityChange) > Product.MAX_STOCK) {
            throw new ShopException(String.format(Locale.ROOT,
                    "Change amount cannot be more than %,d.", Product.MAX_STOCK));
        }
        Product product = productService.findById(productId);
        if (quantityChange > 0) {
            product.increaseStock(quantityChange);
        } else {
            product.decreaseStock(-quantityChange);
        }
        productService.saveProduct(product);
        InventoryChange change = new InventoryChange(idGenerator.nextId("IC"), productId,
                admin.getId(), quantityChange, product.getStock(), LocalDateTime.now());
        changeRepository.save(change);
        return change;
    }

    public List<InventoryChange> getChangeHistory(User admin, String productId) {
        AccessPolicy.requireAdmin(admin);
        productService.findById(productId);
        List<InventoryChange> result = new ArrayList<>();
        for (InventoryChange change : changeRepository.findAll()) {
            if (change.productId().equals(productId)) {
                result.add(change);
            }
        }
        return result;
    }
}
