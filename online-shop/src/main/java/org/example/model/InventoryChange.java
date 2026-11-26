package org.example.model;

import java.time.LocalDateTime;

/** Log entry for one stock change by the admin. */
public record InventoryChange(String id, String productId, String changedBy,
        int quantityChange, int stockAfter, LocalDateTime changedAt) {
}
