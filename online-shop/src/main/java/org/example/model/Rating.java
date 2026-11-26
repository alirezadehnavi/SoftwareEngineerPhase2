package org.example.model;

public record Rating(int score) {

    public static final int MIN_SCORE = 1;
    public static final int MAX_SCORE = 5;

    public Rating {
        if (score < MIN_SCORE || score > MAX_SCORE) {
            throw new ShopException("Rating must be between 1 and 5.");
        }
    }
}
