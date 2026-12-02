package org.example.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.example.model.Product;
import org.example.model.ProductFilter;
import org.example.model.ShopException;
import org.example.model.SortOption;
import org.example.repository.Repository;

/** What customers can see: active products, search, filter and sort. Nothing is changed here. */
public class ProductCatalogService {

    public static final int MAX_SEARCH_LENGTH = 100;

    private final Repository<Product> productRepository;
    private final CategoryService categoryService;

    public ProductCatalogService(Repository<Product> productRepository,
            CategoryService categoryService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
    }

    public Product findActiveProduct(String productId) {
        return productRepository.findById(productId)
                .filter(Product::isActive)
                .orElseThrow(() -> new ShopException("Product not found."));
    }

    public List<Product> getActiveProducts() {
        List<Product> result = new ArrayList<>();
        for (Product product : productRepository.findAll()) {
            if (product.isActive()) {
                result.add(product);
            }
        }
        return result;
    }

    public List<Product> getProductsByCategory(String categoryId) {
        categoryService.findActiveCategory(categoryId);
        List<Product> result = new ArrayList<>();
        for (Product product : getActiveProducts()) {
            if (product.getCategory().getId().equals(categoryId)) {
                result.add(product);
            }
        }
        return result;
    }

    // searches name, brand, category and description
    public List<Product> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new ShopException("Search text cannot be empty.");
        }
        String trimmedKeyword = keyword.trim();
        if (trimmedKeyword.length() > MAX_SEARCH_LENGTH) {
            throw new ShopException("Search text is too long (max "
                    + MAX_SEARCH_LENGTH + " characters).");
        }
        String lowerKeyword = trimmedKeyword.toLowerCase(Locale.ROOT);
        List<Product> result = new ArrayList<>();
        for (Product product : getActiveProducts()) {
            if (containsKeyword(product, lowerKeyword)) {
                result.add(product);
            }
        }
        return result;
    }

    public List<Product> filter(ProductFilter productFilter) {
        if (productFilter.categoryId() != null) {
            categoryService.findActiveCategory(productFilter.categoryId());
        }
        List<Product> result = new ArrayList<>();
        for (Product product : getActiveProducts()) {
            if (productFilter.matches(product)) {
                result.add(product);
            }
        }
        return result;
    }

    // returns a new list, the input is not changed
    public List<Product> sort(List<Product> productList, SortOption option) {
        List<Product> sorted = new ArrayList<>(productList);
        sorted.sort(comparatorFor(option));
        return sorted;
    }

    private boolean containsKeyword(Product product, String lowerKeyword) {
        String name = product.getName().toLowerCase(Locale.ROOT);
        String brand = product.getDetails().brand().toLowerCase(Locale.ROOT);
        String category = product.getCategory().getName().toLowerCase(Locale.ROOT);
        String description = product.getDetails().description().toLowerCase(Locale.ROOT);
        return name.contains(lowerKeyword)
                || brand.contains(lowerKeyword)
                || category.contains(lowerKeyword)
                || description.contains(lowerKeyword);
    }

    private Comparator<Product> comparatorFor(SortOption option) {
        Comparator<Product> byPrice =
                Comparator.comparingLong(product -> product.getPrice().amount());
        // same createdAt is possible, then the creation order decides
        List<String> creationOrder = new ArrayList<>();
        for (Product product : productRepository.findAll()) {
            creationOrder.add(product.getId());
        }
        return switch (option) {
            case CHEAPEST -> byPrice;
            case MOST_EXPENSIVE -> byPrice.reversed();
            case NEWEST -> Comparator.comparing(Product::getCreatedAt)
                    .thenComparingInt(product -> creationOrder.indexOf(product.getId()))
                    .reversed();
            case MOST_POPULAR -> Comparator.comparingInt(Product::getSoldCount).reversed();
            case HIGHEST_RATED ->
                    Comparator.comparingDouble(Product::getAverageRating).reversed();
        };
    }
}
