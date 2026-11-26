package org.example.model;

import java.time.LocalDateTime;

/** A review by a customer who bought the product. */
public class Review {

    public static final int MAX_TEXT_LENGTH = 500;

    private final String id;
    private final String authorId;
    private final String authorName;
    private final String text;
    private final LocalDateTime createdAt;

    public Review(String id, String authorId, String authorName, String text) {
        String trimmedText = text == null ? "" : text.trim();
        if (trimmedText.isEmpty()) {
            throw new ShopException("Review text cannot be empty.");
        }
        if (trimmedText.length() > MAX_TEXT_LENGTH) {
            throw new ShopException("Review text cannot be longer than "
                    + MAX_TEXT_LENGTH + " characters.");
        }
        this.id = id;
        this.authorId = authorId;
        this.authorName = authorName;
        this.text = trimmedText;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getAuthorId() {
        return authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public String getText() {
        return text;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
