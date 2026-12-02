package com.annotateai.item;

import com.annotateai.classifier.Category;
import java.time.Instant;

public record ItemResponse(Long id, String text, Category suggestedLabel,
                           Double confidence, Instant createdAt) {
    public static ItemResponse from(Item i) {
        return new ItemResponse(i.getId(), i.getText(), i.getSuggestedLabel(),
                i.getConfidence(), i.getCreatedAt());
    }
}