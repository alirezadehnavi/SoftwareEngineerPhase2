package org.example.service;

import java.util.ArrayList;
import java.util.List;

import org.example.model.Category;
import org.example.model.Product;
import org.example.model.ProductDetails;
import org.example.model.ShopException;
import org.example.model.User;
import org.example.repository.Repository;

/** Adding and changing products (admin) and finding a product by its id. */
public class ProductService {

    private final Repository<Product> productRepository;
    private final IdGenerator idGenerator;
    private final CategoryService categoryService;

    public ProductService(Repository<Product> productRepository, IdGenerator idGenerator,
            CategoryService categoryService) {
        this.productRepository = productRepository;
        this.idGenerator = idGenerator;
        this.categoryService = categoryService;
    }

    public Product createProduct(User admin, ProductDetails details, String categoryId,
            int stock) {
        AccessPolicy.requireAdmin(admin);
        Category category = categoryService.findActiveCategory(categoryId);
        Product product = idGenerator.create("P", id -> new Product(id, details, category, stock));
        productRepository.save(product);
        return product;
    }

    // both are checked first, so nothing changes if one is wrong
    public Product editProduct(User admin, String productId, ProductDetails details,
            String categoryId) {
        AccessPolicy.requireAdmin(admin);
        Product product = findById(productId);
        Category category = categoryService.findActiveCategory(categoryId);
        product.updateDetails(details);
        product.changeCategory(category);
        productRepository.save(product);
        return product;
    }

    // old orders that have this product are not changed
    public void deactivateProduct(User admin, String productId) {
        AccessPolicy.requireAdmin(admin);
        Product product = findById(productId);
        product.deactivate();
        productRepository.save(product);
    }

    public void activateProduct(User admin, String productId) {
        AccessPolicy.requireAdmin(admin);
        Product product = findById(productId);
        product.activate();
        productRepository.save(product);
    }

    // other services save the products they change (stock, sales, reviews) with this
    public void saveProduct(Product product) {
        productRepository.save(product);
    }

    public Product findById(String productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ShopException("Product not found."));
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(productRepository.findAll());
    }
}
