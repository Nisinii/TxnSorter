package com.annotateai.annotation;

public class AlreadyReviewedException extends RuntimeException {
    public AlreadyReviewedException(Long itemId) {
        super("Item already reviewed: " + itemId);
    }
}