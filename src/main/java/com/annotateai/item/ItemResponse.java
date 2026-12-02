package com.annotateai.item;

import java.time.Instant;

public record ItemResponse(Long id, String text, Instant createdAt) {
    public static ItemResponse from(Item i) {
        return new ItemResponse(i.getId(), i.getText(), i.getCreatedAt());
    }
}